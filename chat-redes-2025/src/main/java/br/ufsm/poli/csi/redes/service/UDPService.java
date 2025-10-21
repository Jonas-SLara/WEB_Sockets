package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Usuario;

//Esta interface define o Contrato da Camada de Rede (o que o resto da aplicação pode fazer).
public interface UDPService {

    /* Envia uma mensagem para um destinatário que pode ser individual ou chat geral */
    void enviarMensagem(String mensagem, Usuario destinatario, boolean chatGeral);

    /* Notifica que o próprio usuário foi alterado */
    void usuarioAlterado(Usuario usuario);

    /* Adiciona um listener para indicar o recebimento de mensagens */
    void addListenerMensagem(UDPServiceMensagemListener listener);

    /* Adiciona um listener para indicar recebimento e/ou alterações em usuários */
    void addListenerUsuario(UDPServiceUsuarioListener listener);
    
    /* Encerra o chat */
    void notificarFimChat();
}
