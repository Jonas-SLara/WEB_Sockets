package br.ufsm.poli.csi.redes.swing;

import br.ufsm.poli.csi.redes.model.Usuario;
import br.ufsm.poli.csi.redes.service.UDPServiceMensagemListener;

import javax.swing.*;

/*Recebe mensagens e exibe na aba correta */
public class MensagemListener implements UDPServiceMensagemListener {
    private JTabbedPane tabbedPane;

    public MensagemListener(JTabbedPane tabbedPane) {
        this.tabbedPane = tabbedPane;
    }

    @Override
    public void mensagemRecebida(String mensagem, Usuario remetente, boolean chatGeral) {
        PainelChatPVT painel = null;
        if (chatGeral) {
            painel = (PainelChatPVT) tabbedPane.getComponentAt(0);
        } else {
            for (int i = 1; i < tabbedPane.getTabCount(); i++) {
                PainelChatPVT p = (PainelChatPVT) tabbedPane.getComponentAt(i);
                if (p.getUsuario().equals(remetente)) {
                    painel = p;
                    break;
                }
            }
        }
        if (painel != null) {
            painel.getAreaChat().append(remetente.getNome() + "> " + mensagem + "\n");
        }
    }
}