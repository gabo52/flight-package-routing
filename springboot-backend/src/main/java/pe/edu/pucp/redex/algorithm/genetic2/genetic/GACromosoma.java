package pe.edu.pucp.redex.algorithm.genetic2.genetic;

import pe.edu.pucp.redex.model.Aeropuerto;


public class GACromosoma {
    private GAGen[] genes;
    private double distance;

    public GAGen[] getGenes() {
        return this.genes;
    }

    public void setGenes(GAGen[] genes) {
        this.genes = genes;
    }

    public GACromosoma (GACromosoma cromosoma) {
        GAGen[] genesCopia = cromosoma.getGenes();
        this.genes = new GAGen[genesCopia.length];
        for(int i=0; i<genesCopia.length ;i++){
            this.genes[i] = new GAGen(genesCopia[i]);
        }

        this.distance = calcularDistancia();
    }

    public GACromosoma(GAGen[] genes) {
        this.genes = new GAGen[genes.length];
        for(int i=0; i<genes.length ;i++){
            this.genes[i] = new GAGen(genes[i]);
        }

        this.distance = calcularDistancia();
    }

    private double calcularDistancia(){
        double total = 0.0f;
        for(int i = 0; i < this.genes.length - 1; i++) {
            int j=1;
        }
        return total;   
    }

    //static Cromosoma crear(ArrayList<Gen>  points){
    static GACromosoma crear(String cori, String cdes){
        /*
        final ArrayList<Gen> genes = new ArrayList<Gen>(points);
        Collections.shuffle(genes);
        return new Cromosoma(genes);

         */
        /*
        final ArrayList<Gen> genes = new ArrayList<Gen>();
        LectorArchivos lectorArchivos = new LectorArchivos();
        ArrayList<Aeropuerto> aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        ArrayList<Vuelo> vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);
        for (Vuelo vuelo : vuelos){
            if(vuelo.getAeropuertoOrigen().getCodigo()==cori){

            }

        }
        return new Cromosoma(genes);

         */
        return null;
    }

    @Override
    public String toString(){
        final StringBuilder builder = new StringBuilder();
        for(final GAGen GAGen : this.genes){
            builder.append(GAGen.toString()).append((" : "));
        }
        return builder.toString();
    }

    public void imprimirRuta(){
        for(int i = 0; i<this.genes.length; i++){
            Aeropuerto aeropuerto = this.genes[i].getAeropuerto();
            try{
                if(i!=this.genes.length-1){
                    System.out.print(aeropuerto.getCodigo()+" -> " );
                }else{
                    System.out.println(aeropuerto.getCodigo());
                }
            }catch (Exception e){
                System.out.println(" NULL ");
            }
        }
    }

    public boolean contieneAeropuerto (Aeropuerto aeropuerto){
        GAGen[] gens = this.getGenes();
        for(int i = 0; i <gens.length; i++){
            Aeropuerto auxAeropuerto = gens[i].getAeropuerto();
            if(auxAeropuerto==null)continue;
            if(auxAeropuerto.getCodigo().equals(aeropuerto.getCodigo()))return true;
        }

        return false;
    }

    public double getDistance() {
        return this.distance;
    }
    // TODO
    //Revisar codigo y adaptar

    public Aeropuerto obtenerUltimoAeropuertoRutaActual(int indice){
        GAGen[] genes = this.getGenes();

        if(genes!=null && genes[indice]!=null){
            GAGen ultimoGenRutaActual = genes[indice];
            return ultimoGenRutaActual.getAeropuerto();
        }else{
            return null;
        }
    }

    public Aeropuerto obtenerAeropuertoDestino(){
        GAGen[] genes = this.getGenes();
        return genes[genes.length-1].getAeropuerto();
    }

    public boolean esVueloDirecto(){
        GAGen[] genes = this.getGenes();
        return  genes.length == 2;
    }



}
