package br.ufsm.poli.csi.redes.service;
import lombok.SneakyThrows;

/** Thread para verificar usuarios offline e desligar eles*/
public class VerificaUsuariosOffline implements Runnable {

    private final UDPServiceImpl service;

    public VerificaUsuariosOffline(UDPServiceImpl service) {
        this.service = service;
    }

    @Override
    @SneakyThrows
    public void run() {
        while (true) {
            Thread.sleep(5000);
            service.verificarUsuariosInativos();
        }
    }
}

