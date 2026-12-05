package pagos;

public class Tarjeta {

    public double saldo;

    public Tarjeta() {
    }

    public String pagar(Double totalAPagar){

        if (saldo < totalAPagar){
            return "saldo insuficiente";
        }else {
            saldo -= totalAPagar;
            return "Compra exitosa, su saldo actual es " + saldo;
        }

    }

}
