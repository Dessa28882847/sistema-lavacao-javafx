package br.edu.ifsc.fln.exception;

public class DAOException extends Exception {

    //Construtor padão
    public DAOException() {
    }

    //Conatrutor passando uma mensagem
    public DAOException(String msg) {
        super(msg);
    }

    //Contrutor passando a causa
    public DAOException(Exception cause) {
        super(cause);
    }

    //Construtor passando uma mensagem mantendo a causa
    public DAOException(String msg, Exception cause) {
        super(msg, cause);
    }
}
