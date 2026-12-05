package pagos;


public class Deuna {

    public double saldo;

    public Deuna() {
    }

    public String procesarPago(Double totalAPagar){

         if (saldo < totalAPagar){
              return "saldo insuficiente";
         }else {
             saldo -= totalAPagar;
             return "Compra exitosa, su saldo actual es " + saldo;
         }

    }



}
