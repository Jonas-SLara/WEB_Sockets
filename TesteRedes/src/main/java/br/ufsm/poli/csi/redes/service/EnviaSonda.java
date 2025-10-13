package br.ufsm.poli.csi.redes.service;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.ufsm.poli.csi.redes.model.Mensagem;
import br.ufsm.poli.csi.redes.model.TipoMensagem;
import lombok.SneakyThrows;

public class EnviaSonda implements Runnable{

    private final UDPServiceImpl service;

    public EnviaSonda(UDPServiceImpl service){
        this.service = service;
    }

    @SneakyThrows
    @Override
    public void run() {
        while (true) {
            Thread.sleep(5000);
            if (service.getUsuario() == null) {
                continue;
            }

            //montando a mensagem
            Mensagem mensagem = new Mensagem();
            mensagem.setTipoMensagem(TipoMensagem.sonda);
            mensagem.setUsuario(service.getUsuario().getNome());
            mensagem.setStatus(service.getUsuario().getStatus().toString());
                
            //Serializando a mensagem -> string json -> array de bytes
            ObjectMapper mapper = new ObjectMapper();
            String strMensagem = mapper.writeValueAsString(mensagem);
            byte[] bMensagem = strMensagem.getBytes();

            //de 192.168.0.1 até 192.168.0.254 cria um pacote UDP e envia para a rede
            for (int i = 1; i < 255; i++) {
                DatagramPacket pacote = new DatagramPacket(
                    bMensagem,
                    bMensagem.length,
                    InetAddress.getByName("192.168.0." + i),
                    8080
                );
                
                //aqui outro try with resources para fechar o socket após o uso
                try (DatagramSocket socket = new DatagramSocket()) {
                    socket.send(pacote);
                }
            }
        }
    }
}
