package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Mensagem;
import br.ufsm.poli.csi.redes.model.TipoMensagem;
import br.ufsm.poli.csi.redes.model.Usuario;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UDPServiceImpl implements UDPService {

    private Usuario usuario = null;
    private UDPServiceMensagemListener mensagemListener = null;
    private UDPServiceUsuarioListener usuarioListener = null;

    // Armazena usuários online com o último timestamp recebido
    private final Map<Usuario, Long> usuariosOnline = new ConcurrentHashMap<>();

    public UDPServiceImpl() {
        new Thread(new EnviaSonda(this)).start();
        new Thread(new RecebeMensagens(this)).start();
        new Thread(new VerificaUsuariosOffline(this)).start();
    }

    public Usuario getUsuario(){
        return this.usuario;
    }

    /** atualiza o mapa de usuários online */
    public void atualizarUsuarioOnline(Usuario u){
        usuariosOnline.put(u, System.currentTimeMillis());
    }

    /** notificar usuario adicionado */
     public void notificarUsuarioAdicionado(Usuario u) {
        if (usuarioListener != null) {
            usuarioListener.usuarioAdicionado(u);
        }
    }

    /** notificar que uma mensagem foi recebida */
    public void notificarMensagem(String msg, Usuario remetente, boolean chatGeral) {
        if (mensagemListener != null) {
            mensagemListener.mensagemRecebida(msg, remetente, chatGeral);
        }
    }

    /** verifica e remove usuarios inativos */
    public void verificarUsuariosInativos(){
        long agora = System.currentTimeMillis();

        for(Usuario u : new HashSet<>(usuariosOnline.keySet())){
            Long ultimoPing = usuariosOnline.get(u);
            if(ultimoPing != null && (agora - ultimoPing) > 30000){
                usuariosOnline.remove(u);
                if(usuarioListener != null){
                    usuarioListener.usuarioRemovido(u);
                }
            }
        }
    }


    @Override
    public void enviarMensagem(String mensagem, Usuario destinatario, boolean chatGeral) {

        try {
            // cria um objeto mensagem e converte em uma string json e depois em um buffer de bytes
            ObjectMapper mapper = new ObjectMapper();
            Mensagem msg = new Mensagem();
            msg.setTipoMensagem(chatGeral ? TipoMensagem.msg_grupo : TipoMensagem.msg_individual);
            msg.setUsuario(usuario.getNome());
            msg.setStatus(usuario.getStatus().toString());
            msg.setMsg(mensagem);

            String json = mapper.writeValueAsString(msg);
            byte[] dados = json.getBytes();

            //envia dados para todos na rede
            if (chatGeral) {
                for (int i = 1; i < 255; i++) {
                    try {
                        InetAddress ip = InetAddress.getByName("192.168.0." + i);
                        DatagramPacket pacote = new DatagramPacket(dados, dados.length, ip, 8080);
                        DatagramSocket socket = new DatagramSocket();
                        socket.send(pacote);
                        socket.close();
                    } catch (Exception e) {
                        // Ignora erros de IP
                    }
                }
            } 
            //envia os dados do pacote para o ip do destinatario
            else {
                DatagramPacket pacote = new DatagramPacket(dados, dados.length, destinatario.getEndereco(), 8080);
                DatagramSocket socket = new DatagramSocket();
                socket.send(pacote);
                socket.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void usuarioAlterado(Usuario usuario) {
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
}
