package br.ufsm.poli.csi.redes.model;

/*Toda interação — descoberta, mensagens diretas, grupo ou encerramento
— é representada por uma instância dessa classe. */

public class Mensagem {

    private TipoMensagem tipoMensagem;
    private String usuario;
    private String status;
    private String msg;

    public Mensagem(){}

    public Mensagem(TipoMensagem tipoMensagem, String usuario, String status, String msg){
        this.tipoMensagem = tipoMensagem;
        this.usuario = usuario;
        this.msg = msg;
        this.status = status;
    }

    public TipoMensagem getTipoMensagem() {
        return tipoMensagem;
    }

    public void setTipoMensagem(TipoMensagem tipoMensagem) {
        this.tipoMensagem = tipoMensagem;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    @Override
    public String toString() {
        return "Mensagem: " +
        "\n msg: " + this.msg +
        "\n status: " + this.status +
        "\n usuario: " + this.usuario +
        "\n tipo: " + this.tipoMensagem;
    }
}
