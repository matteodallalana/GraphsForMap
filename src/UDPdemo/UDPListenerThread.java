package src.UDPdemo;

import src.Graphs.NodeMap;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class UDPListenerThread extends Thread{
    public static final int MIN_PORT = 6500;
    public static final int MAX_PORT = 6000;

    private final DatagramSocket socket;
    private final int porta;
    private final Object lock = new Object();

    private volatile boolean running = true;
    private volatile boolean alive = true;

    private String targetID;
    private int targetColonna = -1;
    private int targetRiga = -1;
    private long targetVersion = 0;

    private int punti;
    private String stato = "";

    public UDPListenerThread() throws SocketException{
        super("UDPListenerThread");
        setDaemon(true);
        this.porta = trovaPortaLibera(MIN_PORT, MAX_PORT);
        this.socket = new DatagramSocket(this.porta);
    }

    private static int trovaPortaLibera(int min, int max) throws SocketException{
        for(int p = min; p <= max; p++){
            try{
                DatagramSocket test = new DatagramSocket(p);
                test.close();
                return p;
            }catch (SocketException ignored){
            }
        }
        throw new SocketException("Nessuna porta UDP disponibile tra " + min + " e " + max);
    }

    public int getPorta() {
        return porta;
    }

    public boolean isAlivePlayer(){
        return alive;
    }

    public int getPunti(){
        synchronized (lock){
            return punti;
        }
    }

    public String getStato(){
        synchronized (lock){
            return stato;
        }
    }

    public long getTargetVersion(){
        synchronized (lock){
            return targetVersion;
        }
    }

    public String getTargetID(){
        synchronized (lock){
            return targetID;
        }
    }

    public String awaitNextTarget(long lastVersion) throws InterruptedException{
        synchronized (lock){
            while(running && alive && targetVersion <= lastVersion){
                lock.wait();
            }
            return alive ? targetID : null;
        }
    }

    @Override
    public void run(){
        byte[] buf = new byte[1024];

        while (running){
            try{
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);

                String msg = new String(
                        packet.getData(),
                        packet.getOffset(),
                        packet.getLength(),
                        StandardCharsets.UTF_8
                ).trim();

                if(!msg.isEmpty()){
                    gestisciComando(msg);
                }
            }catch(SocketException e){
                if(running){
                    System.out.println("[UDP] Socket chiuso; " + e.getMessage());
                }
                break;
            }catch (IOException e){
                if(running){
                    System.out.println("[UDP] Sopcket chiuso; " + e.getMessage());
                }
            }
        }
    }

    private void gestisciComando(String msg){
        String[] parti = msg.split(",");
        String cmd = parti[0].trim();

        switch (cmd){
            case "TARGET":
                if(parti.length == 3){
                    int col = Integer.parseInt(parti[1].trim());
                    int riga = Integer.parseInt(parti[2].trim());
                    synchronized (lock){
                        this.targetColonna = col;
                        this.targetRiga = riga;
                        this.targetID = NodeMap.buildId(riga, col);
                        this.targetVersion ++;
                        lock.notifyAll();
                    }
                    System.out.println("[UDP] TARGET -> col = " + targetColonna + "riga = " + targetRiga);
                }
                break;

        }
    }
}
