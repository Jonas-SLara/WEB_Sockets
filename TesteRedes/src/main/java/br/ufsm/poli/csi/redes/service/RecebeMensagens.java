package br.ufsm.poli.csi.redes.service;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.ufsm.poli.csi.redes.model.Mensagem;
import br.ufsm.poli.csi.redes.model.StatusUsuario;
import br.ufsm.poli.csi.redes.model.Usuario;
import lombok.SneakyThrows;

// Thread que escuta mensagens recebidas
public class RecebeMensagens implements Runnable {

    private final UDPServiceImpl service;

    public RecebeMensagens(UDPServiceImpl service) {
        this.service = service;
    }

    @SneakyThrows
    @Override
    public void run() {
        //buffer para receber dados e um mapper para fazer json -> objeto
        byte[] buffer = new byte[2048];
        ObjectMapper mapper = new ObjectMapper();

        //abre socket na porta 8080 para escutar msg, e acaba ao final
        try (DatagramSocket socket = new DatagramSocket(8080)) {
            //entra em um loop infinito para receber pacotes
            while (true) {
                DatagramPacket pacote = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacote);
                
                //processa a mensagen convertendo o buffer do pacote e depoi criando o objeto msg
                String msgJson = new String(pacote.getData(), 0, pacote.getLength());
                Mensagem msg = mapper.readValue(msgJson, Mensagem.class);

                // Ignora mensagens enviadas por si mesmo
                if (service.getUsuario() == null || 
                    msg.getUsuario().equals(service.getUsuario().getNome())) {
                    continue;
                }

                InetAddress ipRemetente = pacote.getAddress();
                Usuario remetente = new Usuario();
                remetente.setNome(msg.getUsuario());
                remetente.setEndereco(ipRemetente);
                remetente.setStatus(StatusUsuario.valueOf(msg.getStatus()));

                //adiciona o novo usuario
                service.atualizarUsuarioOnline(remetente);

                //tratar o tipo da mensagem
                switch (msg.getTipoMensagem()) {
                    case sonda:
                        service.notificarUsuarioAdicionado(remetente);
                        break;
                    case msg_individual:
                        service.notificarMensagem(msg.getMsg(), remetente, false);
                        break;
                    case msg_grupo:
                        service.notificarMensagem(msg.getMsg(), remetente, true);
                        break;
                    case fim_chat:
                        // É possivel notificar a UI para fechar a aba
                        // Isso pode ser feito adicionando outro listener, se desejar
                        break;
                }
            }
        }
    }
}
