package io.github.AlessandroRodriguesDeOliveira;


import java.io.*;

public class SQL {
    public final static String MYSQLTXT = "/home/alessandro/Documentos/mysql.txt";
    public final static String INDICESTXT = "/home/alessandro/Documentos/indices.txt";
    
    public boolean gravar(String nome, Integer idade) {
        int id;
        int bytes;
        String linha;

        try ( DataOutputStream mysqlFile = new DataOutputStream(
                new FileOutputStream(MYSQLTXT, true));

              DataOutputStream indicesFile = new DataOutputStream(
                      new FileOutputStream(INDICESTXT, true))

        ){
            linha = lerUltimo();
            id = Integer.parseInt(linha.split(";")[0]) + 1;
            
            if(linha.equals("0;0")){
                bytes = 0;
            }else{
                bytes = Integer.parseInt(linha.split(";")[1]) + 56;
            }

            mysqlFile.writeUTF(String.format("%-50s", nome));
            mysqlFile.writeInt(idade);

            indicesFile.writeUTF(id + ";" + bytes);

            mysqlFile.flush();
            indicesFile.flush();

            System.out.println("Gravado!");

            return true;

        }catch (IOException e){
            System.out.println("Error: " + e);
            return false;
        }
    }

    public int ler(int id){
        int retorno = -1;

        try(
                RandomAccessFile mysqlFile = new RandomAccessFile(
                        MYSQLTXT, "r");

                DataInputStream indicesFile = new DataInputStream(
                        new FileInputStream(INDICESTXT))
                ){

                while (true) {
                    try{
                        String valor = indicesFile.readUTF();

                        if (Integer.parseInt((valor.split(";")[0])) == id) {
                            mysqlFile.seek(Long.parseLong(valor.split(";")[1]));
                            System.out.println("Nome\tIdade");
                            System.out.println(mysqlFile.readUTF().trim() + "\t" + mysqlFile.readInt());
                            retorno = Integer.parseInt((valor.split(";")[0]));

                        }
                    }catch (EOFException e){
                        if(retorno == -1) System.out.println("Não encontrado");
                        break;
                    }
                }

        }catch (IOException e){
            System.out.println("Error: " + e);
        }
        return retorno;
    }

    public String lerUltimo(){
        String valor = "0;0";
        try(
            DataInputStream p = new DataInputStream(new FileInputStream(INDICESTXT))){
            while (true){
                try{
                    valor = (String) p.readUTF();
                } catch (EOFException e){
                    break;
                }
            }
        }catch (IOException e){
            System.out.println(e.getMessage());
        }
        return valor;

    }
}
