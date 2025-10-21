package br.ufsm.poli.csi.redes.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

/*
 * Objeto Mensagem que será trocado entre usuários (nós) da rede
 * em geral possui tipo, status e nome do usuario em si além do conteudo
 */
public class Mensagem {
    private TipoMensagem tipoMensagem;
    private String usuario;
    private String status;
    private String msg;

    public enum TipoMensagem{
        fim_chat, sonda, msg_individual, msg_grupo
    }
}