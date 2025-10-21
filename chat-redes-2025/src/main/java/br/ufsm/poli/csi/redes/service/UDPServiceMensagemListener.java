package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Usuario;

//sta interface lida com o Recebimento de Dados (a entrada de dados da rede)
public interface UDPServiceMensagemListener {
    
    /* Notifica a rede que uma mensagem foi recebida a um remetente que pode ser
     * um índividuo ou o chat geral */
    void mensagemRecebida(String mensagem, Usuario remetente, boolean chatGeral);
}
