package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Usuario;

//Essa interface é o canal de comunicação para mensagens recebidas, individuais e de grupo.

public interface UDPServiceMensagemListener {

    /**
     * Notifica que uma mensagem foi recebida
     * @param mensagem
     * @param remetente
     * @param chatGeral true se for msg_grupo, false se for msg_individual
     */
    void mensagemRecebida(String mensagem, Usuario remetente, boolean chatGeral);
}
