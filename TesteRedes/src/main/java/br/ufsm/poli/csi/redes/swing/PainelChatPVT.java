package br.ufsm.poli.csi.redes.swing;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import br.ufsm.poli.csi.redes.model.Usuario;
import br.ufsm.poli.csi.redes.service.UDPService;
import lombok.Getter;

/** PainelChatPVT: Representa uma aba de chat (privado ou geral),
 *  com área de mensagens e campo de entrada. */
@Getter
public class PainelChatPVT extends JPanel {
    
    private JTextArea areaChat;
    private JTextField campoEntrada;
    private Usuario usuario;
    private boolean chatGeral;
    private  UDPService udpService;

    public PainelChatPVT(
        Usuario usuario,
        boolean chatGeral,
        UDPService udpService,
        Usuario meuUsuario){
        
        this.usuario = usuario;
        this.chatGeral = chatGeral;
        this.udpService = udpService;
        this.areaChat = new JTextArea();
        this.campoEntrada = new JTextField();

        setLayout(new GridBagLayout());
        areaChat.setEditable(false);

        campoEntrada.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                ((JTextField) e.getSource()).setText("");
                areaChat.append(meuUsuario.getNome() + "> " + e.getActionCommand() + "\n");
                udpService.enviarMensagem(e.getActionCommand(), usuario, chatGeral);
            }
        });

        add(new JScrollPane(areaChat), new GridBagConstraints(
                0, 0, 1, 1, 1, 1, GridBagConstraints.CENTER,
                GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0
        ));
        add(campoEntrada, new GridBagConstraints(
                0, 1, 1, 1, 1, 0, GridBagConstraints.SOUTH,
                GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0
        ));

    }
}
