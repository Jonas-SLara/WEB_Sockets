package br.ufsm.poli.csi.redes.swing;

import br.ufsm.poli.csi.redes.model.Usuario;
import br.ufsm.poli.csi.redes.service.UDPServiceUsuarioListener;

import javax.swing.*;

/*Atualiza a lista de usuários na interface quando alguém entra, sai ou muda de status. */
public class UsuarioListener implements UDPServiceUsuarioListener {
    private DefaultListModel<Usuario> dfListModel;

    public UsuarioListener(DefaultListModel<Usuario> dfListModel) {
        this.dfListModel = dfListModel;
    }

    @Override
    public void usuarioAdicionado(Usuario usuario) {
        dfListModel.removeElement(usuario);
        dfListModel.addElement(usuario);
    }

    @Override
    public void usuarioRemovido(Usuario usuario) {
        dfListModel.removeElement(usuario);
    }

    @Override
    public void usuarioAlterado(Usuario usuario) {
        dfListModel.removeElement(usuario);
        dfListModel.addElement(usuario);
    }
}
