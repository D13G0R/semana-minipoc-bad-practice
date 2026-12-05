package pagos;

public class Nequi {

    public double saldo;

    public Nequi() {
    }

    public String hacerPago(Double totalAPagar){

        if (saldo < totalAPagar){
            return "saldo insuficiente";
        }else {
            saldo -= totalAPagar;
            return "Compra exitosa, su saldo actual es " + saldo;
        }

    }



}
