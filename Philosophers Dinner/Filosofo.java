import java.util.concurrent.Semaphore;

class Filosofo extends Thread {
    private int id;
    private Semaphore garfoesquerdo;
    private Semaphore garfodireito;
    private int contadorRefeicoes;
    private volatile boolean executando = true;



    public void pararExecucao() {
        this.executando = false;
    }

    public Filosofo(int id, Semaphore garfoesquerdo, Semaphore garfodireito) {
        this.id = id;
        this.garfoesquerdo = garfoesquerdo;
        this.garfodireito = garfodireito;
        this.contadorRefeicoes = 0;
    }

    public void run () {
        try {
            while(executando) {
                pensar();
                boolean garfosPegos = false;
                try {
                    if (pegueGarfos() == true) {
                        garfosPegos = true;
                        comer();
                        contadorRefeicoes++;
                        System.out.println("Filósofo " + this.id + " Terminou de comer. (comeu pela " + contadorRefeicoes + "° vez)");

                    }
                } finally {
                    if (garfosPegos == true) {
                        abaixarGarfos();



                        }
                    }

                }

        } catch (InterruptedException e) {

        }
    }


    public int getContadorRefeicoes() {
        return contadorRefeicoes;
    }

    private void pensar() throws InterruptedException {
        System.out.println("Filosofo " + this.id + " está pensando.");
        Thread.sleep((long)(Math.random() * (double)1000.0F));
    }

    private boolean pegueGarfos() throws InterruptedException {
        double escolha = Math.random();
        if (escolha < 0.5) {
            if (!garfoesquerdo.tryAcquire()) {
                return false;
            }
            System.out.println("Filósofo " + this.id + " pega o garfo esquerdo.");

            if (!garfodireito.tryAcquire()) {
                garfoesquerdo.release();
                System.out.println("Filósofo " + this.id + " solta o garfo esquerdo por não conseguir o direito.");
                return false;
            }
            System.out.println("Filósofo " + this.id + " pega o garfo direito.");
        } else {
            if (!garfodireito.tryAcquire()) {
                return false;
            }
            System.out.println("Filósofo " + this.id + " pega o garfo direito.");

            if (!garfoesquerdo.tryAcquire()) {
                garfodireito.release();
                System.out.println("Filósofo " + this.id + " solta o garfo direito por não conseguir o esquerdo.");
                return false;
            }
            System.out.println("Filósofo " + this.id + " pega o garfo esquerdo.");
        }
        return true;
    }


    private void comer() throws InterruptedException {
        System.out.println("Filosofo " + this.id + " está comendo.");
        Thread.sleep((long)(Math.random() * (double)1000.0F));
    }

    private void abaixarGarfos() {

        double escolha = Math.random();
        if (escolha < 0.5) {
            this.garfoesquerdo.release();
            System.out.println("Filósofo " + this.id + " abaixa o garfo esquerdo.");
            this.garfodireito.release();
            System.out.println("Filósofo " + this.id + " abaixa o garfo direito.");
        } else {
            this.garfodireito.release();
            System.out.println("Filósofo " + this.id + " abaixa o garfo direito.");
            this.garfoesquerdo.release();
            System.out.println("Filósofo " + this.id + " abaixa o garfo esquerdo.");
        }

    }
}