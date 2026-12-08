/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket.exception;

/**
 *
 * @author ThinkPad T14 G2
 */
public class PembayaranException extends Exception {

    public PembayaranException(String pesan) {
        super(pesan);
    }

    public PembayaranException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}

