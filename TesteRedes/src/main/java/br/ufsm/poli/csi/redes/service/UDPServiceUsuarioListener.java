package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Usuario;

//Essa interface define os eventos de ciclo de vida dos usuários na rede.

public interface UDPServiceUsuarioListener {

    /**
     * Notifica que um usuário foi adicionado
     * Quando uma nova sonda é recebida de um IP que ainda não estava na lista.
     * @param usuario
     */
    void usuarioAdicionado(Usuario usuario);

    /**
     * Notifica que um usuário foi removido
     * Quando um usuário deixa de enviar sondas por mais de 30 segundos (expirado).
     * @param usuario
     */
    void usuarioRemovido(Usuario usuario);

    /**
     * Notifica que um usuário foi alterado
     * Quando chega uma nova sonda de um usuário já conhecido, mas com status ou nome diferente.
     * @param usuario
     */
    void usuarioAlterado(Usuario usuario);

}
