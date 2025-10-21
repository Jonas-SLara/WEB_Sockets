package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Mensagem;
import br.ufsm.poli.csi.redes.model.Usuario;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class UDPServiceImpl implements UDPService {

    //representa o nó local desta instancia de chat
    private Usuario usuario = null;
    
    //Componente do Jackson usado para converter objetos Java
    private ObjectMapper mapper = new ObjectMapper();
    
    //marca todos os nós descobertos, o valor Long é o timestamp
    private Map<Usuario, Long> usuariosAtivos = new ConcurrentHashMap<>(); // Para Thread Safety
    private final long TIMEOUT_MS = 30000;
    
    //A referência para a thread que executa a lógica de envio periódico de sondas.
    private Thread listenerSondas = null;
    
    //A referência para a thread que executa a escuta permanente de mensagens (o servidor UDP).
    private Thread listenerServer = null;
    
    //O listener registrado para receber notificações de novas mensagens
    private UDPServiceMensagemListener mensagemListener = null;
    
    //O listener registrado para receber notificações sobre a adição, remoção ou alteração de status de usuários.
    private UDPServiceUsuarioListener usuarioListener = null;

    private class Sondas implements Runnable {
        @SneakyThrows
        public void run() {
            while (true){
                if(usuario == null){
                    continue;
                }else {
                    Mensagem msg = new Mensagem();
                    msg.setTipoMensagem(Mensagem.TipoMensagem.sonda);
                    msg.setUsuario(usuario.getNome());
                    msg.setStatus(usuario.getStatus().toString());
                    String strMensagem = mapper.writeValueAsString(msg);

                    int port = 8080;
                    byte[] bMsg = strMensagem.getBytes();
                    for (int i = 1; i <= 255; i++) {
                        try (DatagramSocket socket = new DatagramSocket(0, usuario.getEndereco());){
                            // Constrói o endereço IP: 192.168.83.i
                            String ipDestino = "192.168.83." + i;
                            InetAddress address = InetAddress.getByName(ipDestino);

                            // EVITA ENVIAR SONDA PARA O PRÓPRIO IP
                            if (address.equals(usuario.getEndereco())) {
                                continue;
                            }

                            // 3. Cria e Envia o Pacote (Unicast)

                            DatagramPacket packet = new DatagramPacket(bMsg, bMsg.length, address, port);

                            socket.send(packet);

                        }
                    }

                }
                Thread.sleep(5000);
            }
        }
    }

    private class ServerRec implements Runnable{

        @Override
        @SneakyThrows
        public void run() {
            DatagramSocket socket = new DatagramSocket(8080);
            while(true){
                DatagramPacket packet = new DatagramPacket(new byte[1024], 1024);
                socket.receive(packet);

                //um jeito de transformar em string
                String json = new String(packet.getData(), 0, packet.getLength());
                String ipRem = packet.getAddress().getHostAddress();
                System.out.println(json);

                Mensagem msg = mapper.readValue(json, Mensagem.class);
                try{
                    if(msg.getTipoMensagem() == Mensagem.TipoMensagem.sonda){
                        //adicionar o usuario a lista de usuarios
                        // Cria o objeto Usuario a partir da Mensagem recebida
                        Usuario novoUsuario = new Usuario(
                                msg.getUsuario(),
                                Usuario.StatusUsuario.valueOf(msg.getStatus()),
                                packet.getAddress() // Endereço IP do remetente
                        );
                        // Notifica o listener (que é o ChatClientSwing)
                        if (usuarioListener != null) {
                            // Só atualiza se não for o próprio usuário
                            if (!novoUsuario.getNome().equals(usuario.getNome())) {
                                usuarioListener.usuarioAdicionado(novoUsuario);
                                usuariosAtivos.put(novoUsuario, System.currentTimeMillis());
                                System.out.println("[SERVICE] Sonda recebida de: " + novoUsuario.getNome());
                            }
                        }
                    }
                    else if (msg.getTipoMensagem() == Mensagem.TipoMensagem.msg_grupo) {
                        //enviar a mensagem pro chat geral
                        if (mensagemListener != null) {
                            Usuario remetente = new Usuario(
                                    msg.getUsuario(),
                                    Usuario.StatusUsuario.valueOf(msg.getStatus()),
                                    packet.getAddress()
                            );
                            mensagemListener.mensagemRecebida(msg.getMsg(), remetente, true);
                        }
                    }
                    else if (msg.getTipoMensagem() == Mensagem.TipoMensagem.fim_chat) {

                        Usuario rem = new Usuario(msg.getUsuario(),
                                Usuario.StatusUsuario.valueOf(msg.getStatus()),
                                packet.getAddress());

                        // Notifica o listener (que é o ChatClientSwing)
                        if (usuarioListener != null) {
                            // Só atualiza se não for o próprio usuário
                            if (!rem.getNome().equals(usuario.getNome())) {
                                usuarioListener.usuarioRemovido(rem);
                                System.out.println("[SERVICE] Sonda recebida de: " + rem.getNome());
                            }
                        }
                    }
                    else if (msg.getTipoMensagem() == Mensagem.TipoMensagem.msg_individual) {
                        // Notifica o listener de mensagem (ChatClientSwing)
                        if (mensagemListener != null) {
                            Usuario remetente = new Usuario(
                                    msg.getUsuario(),
                                    Usuario.StatusUsuario.valueOf(msg.getStatus()),
                                    packet.getAddress()
                            );
                            mensagemListener.mensagemRecebida(msg.getMsg(), remetente, false);
                        }
                    }

                } catch (Exception e){
                    System.out.println("Mensagem ignorada");
                }

            }
        }
    }



    @Override
    @SneakyThrows // Necessário para evitar try/catch excessivo em Socket/IOExceptions
    public void enviarMensagem(String mensagem, Usuario destinatario, boolean chatGeral) {
        // 1. Prepara o objeto Mensagem (o remetente é 'this.usuario')
        Mensagem msg = new Mensagem();
        msg.setUsuario(this.usuario.getNome());
        msg.setStatus(this.usuario.getStatus().toString());
        msg.setMsg(mensagem); // O conteúdo da mensagem

        if(chatGeral){
            // A. ENVIO PARA CHAT GERAL (UNICAST VARRIDO)
            msg.setTipoMensagem(Mensagem.TipoMensagem.msg_grupo);
            String strMensagem = mapper.writeValueAsString(msg);
            byte[] bMsg = strMensagem.getBytes();
            int port = 8080;

            System.out.println("[CLIENT] Enviando mensagem de grupo via Unicast Varrido.");

            // LOOP PARA VARRER TODOS OS IPS NA SUB-REDE 192.168.83.X
            for (int i = 1; i <= 255; i++) {
                try {
                    String ipDestino = "192.168.83." + i;
                    InetAddress address = InetAddress.getByName(ipDestino);

                    // EVITA ENVIAR MENSAGEM PARA O PRÓPRIO IP
                    if (address.equals(usuario.getEndereco())) {
                        continue;
                    }

                    DatagramSocket socket = new DatagramSocket();
                    DatagramPacket packet = new DatagramPacket(bMsg, bMsg.length, address, port);

                    socket.send(packet);
                    socket.close();

                } catch (Exception e) {
                    // Ignora erros silenciosamente
                }
            }
            System.out.println("[CLIENT] Mensagem de Grupo enviada: " + mensagem);
        }
        else {
            // B. ENVIO PARA CHAT INDIVIDUAL (PONTO-A-PONTO)
            msg.setTipoMensagem(Mensagem.TipoMensagem.msg_individual);
            String strMensagem = mapper.writeValueAsString(msg);

            // 2. Configurações de Envio
            DatagramSocket socket = new DatagramSocket();

            // O endereço de destino é o IP armazenado no objeto Usuario
            // O Usuario 'destinatario' deve ter sido populado via Sonda no ServerRec
            InetAddress address = destinatario.getEndereco();
            int port = 8080;

            // 3. Cria e Envia o Pacote
            byte[] bMsg = strMensagem.getBytes();
            DatagramPacket packet = new DatagramPacket(bMsg, bMsg.length, address, port);

            socket.send(packet);
            socket.close();
            System.out.println("[CLIENT] Mensagem individual para " + destinatario.getNome() + ": " + mensagem);
        }
    }

    @Override
    public void usuarioAlterado(Usuario usuario) {
        if(listenerSondas == null){
            listenerSondas = new Thread(new Sondas());
            listenerSondas.start();
        }
        if( listenerServer ==null){
            listenerServer = new Thread(new ServerRec());
            listenerServer.start();
            new Thread(new LimpezaUsuarios()).start();
        }


        this.usuario = usuario;
    }

    @Override
    public void addListenerMensagem(UDPServiceMensagemListener listener) {
        this.mensagemListener = listener;
    }

    @Override
    public void addListenerUsuario(UDPServiceUsuarioListener listener) {
        this.usuarioListener = listener;
    }

    @Override
    @SneakyThrows
    public void notificarFimChat() {
        Mensagem msg = new Mensagem();
        msg.setTipoMensagem(Mensagem.TipoMensagem.fim_chat);
        msg.setUsuario(usuario.getNome());
        msg.setStatus(usuario.getStatus().toString());

        String strMensagem = mapper.writeValueAsString(msg);
        byte[] bMsg = strMensagem.getBytes();
        int port = 8080;

        // Lógica de Unicast Varrido (similar à Sonda)
        try (DatagramSocket socket = new DatagramSocket(0, usuario.getEndereco())) {
            for (int i = 1; i <= 255; i++) {
                try {
                    String ipDestino = "192.168.83." + i;
                    InetAddress address = InetAddress.getByName(ipDestino);
                    if (address.equals(usuario.getEndereco())) {
                        continue;
                    }
                    DatagramPacket packet = new DatagramPacket(bMsg, bMsg.length, address, port);
                    socket.send(packet);
                } catch (Exception e) {
                    // Ignora
                }
            }
        }
        System.out.println("[CLIENT] Notificação de FIM_CHAT enviada.");

        // Opcional: Interromper as threads de rede imediatamente
        if (listenerSondas != null) listenerSondas.interrupt();
        if (listenerServer != null) listenerServer.interrupt();
    }
    // Em UDPServiceImpl.java (Nova classe interna)
    private class LimpezaUsuarios implements Runnable {
        @SneakyThrows
        public void run() {
            while (true) {
                Thread.sleep(TIMEOUT_MS / 3); // Verifica 10 vezes por timeout (a cada 10s)
                long agora = System.currentTimeMillis();

                // Cria uma lista de usuários a remover (para evitar ConcurrentModificationException)
                Set<Usuario> aRemover = new HashSet<>();

                for (Map.Entry<Usuario, Long> entry : usuariosAtivos.entrySet()) {
                    if (agora - entry.getValue() > TIMEOUT_MS) {
                        aRemover.add(entry.getKey());
                    }
                }

                for (Usuario usuarioInativo : aRemover) {
                    usuariosAtivos.remove(usuarioInativo);
                    if (usuarioListener != null) {
                        usuarioListener.usuarioRemovido(usuarioInativo);
                        System.out.println("[SERVICE] Usuário removido por inatividade: " + usuarioInativo.getNome());
                    }
                }
            }
        }
    }


}