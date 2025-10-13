package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Usuario;

/*
 * Essa interface representa o serviço de rede que será responsável por:
 * Enviar e receber mensagens via UDP.
 * Interpretar os tipos de mensagem (sonda, msg_individual, msg_grupo, fim_chat).
 * Notificar a camada de interface sobre novos usuários, alterações, remoções e mensagens recebidas.
 * Manter a lógica de descoberta e status da rede local.
 */

public interface UDPService {

    /**
     * Envia uma mensagem para um destinatário
     * @param mensagem
     * @param destinatario
     * @param chatGeral
     */
    void enviarMensagem(String mensagem, Usuario destinatario, boolean chatGeral);

    /**
     * Notifica que o próprio usuário foi alterado
     * @param usuario
     */
    void usuarioAlterado(Usuario usuario);

    /**
     * Adiciona um listener para indicar o recebimento de mensagens
     * @param listener
     */
    void addListenerMensagem(UDPServiceMensagemListener listener);

    /**
     * Adiciona um listener para indicar recebimento e/ou alterações em usuários
     * @param listener
     */
    void addListenerUsuario(UDPServiceUsuarioListener listener);

}
