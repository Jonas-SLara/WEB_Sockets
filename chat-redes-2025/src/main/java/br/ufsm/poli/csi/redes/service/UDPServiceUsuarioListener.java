package br.ufsm.poli.csi.redes.service;

import br.ufsm.poli.csi.redes.model.Usuario;

//Esta interface lida com a Descoberta e Gerenciamento de Nós (a lista de pares/usuários).
public interface UDPServiceUsuarioListener {

    /* Notifica a rede que um usuário foi adicionado */
    void usuarioAdicionado(Usuario usuario);

    /* Notifica a rede que um usuário foi removido */
    void usuarioRemovido(Usuario usuario);

    /* Notifica a rede que um usuário foi alterado */
    void usuarioAlterado(Usuario usuario);
}
