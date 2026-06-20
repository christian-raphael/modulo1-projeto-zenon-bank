package br.com.zenon;

public class Main {

    static void main() {
        Transaction transaction1 = new Transaction(1, TransactionType.PAYMENT, 9839.64, "C1231006715",
                170136.0, 160296.36, "M1979787155", 0.0, 0.0,
                0, 0);

        Transaction transaction2 = new Transaction(743, TransactionType.CASH_OUT, 850002.52, "C1280323807",
                850002.52, 0.0, "C873221189", 6510099.11, 7360101.63,
                1, 0);

        System.out.println(transaction1);
        System.out.println(transaction2);
    }

}
