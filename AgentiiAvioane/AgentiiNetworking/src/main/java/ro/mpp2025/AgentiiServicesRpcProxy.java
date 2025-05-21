package ro.mpp2025;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Services.IAgentiiObserver;
import ro.mpp2025.Services.IAgentiiService;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class AgentiiServicesRpcProxy implements IAgentiiService {
    private String host;
    private int port;

    private IAgentiiObserver client;
    private static Logger logger = LogManager.getLogger(AgentiiServicesRpcProxy.class);

    private ObjectInputStream input;
    private ObjectOutputStream output;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    public AgentiiServicesRpcProxy(String host, int port) {
        this.host = host;
        this.port = port;
        qresponses = new LinkedBlockingQueue<Response>();
    }

    private void initializeConnection() throws RuntimeException {
        try {
            connection=new Socket(host,port);
            output=new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input=new ObjectInputStream(connection.getInputStream());
            finished=false;
            startReader();
        } catch (IOException e) {
            logger.error("Error initializing connection "+e);
            logger.error(e.getStackTrace());
        }
    }
    private void startReader(){
        Thread tw=new Thread(new ReaderThread());
        tw.start();
    }

    private void handleUpdate(Response response){
        if(response.getType()==ResponseType.BUY_TICHET)
        {
            Tichet tichet= (Tichet) response.data();
            logger.debug(tichet.toString());
            try{
                client.tichetCumparat(tichet);
            }catch (RuntimeException e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
            }
        }
    }

    private boolean isUpdate(Response response)
    {
        return response.getType() == ResponseType.BUY_TICHET;
    }


    @Override
    public Angajat login(Angajat username, IAgentiiObserver client) {
        initializeConnection();
        Angajat angajat = username;
        Request req = new Request.Builder().type(RequestType.LOGIN).data(angajat).build();
        sendRequest(req);
        Response response = readResponse();
        if(response.getType()==ResponseType.OK){
            this.client=client;
            Angajat aa = (Angajat)response.data();
            logger.debug("Angajat in RPC proxy: " + aa.getId());
            return aa;
        }
        if(response.getType()==ResponseType.ERROR){
            closeConnection();
            String err = response.data().toString();
            logger.error(err);
            throw new RuntimeException(err);
        }
        else{
            throw new RuntimeException();
        }
    }

    @Override
    public Angajat getAngajatByUsername(String username) {
        return null;
    }

    @Override
    public Zbor addZbor(Zbor zbor) {
        return null;
    }

    @Override
    public Zbor deleteZbor(Zbor zbor) {
        return null;
    }

    @Override
    public Zbor findZborById(Long id) {
        return null;
    }

    @Override
    public Zbor modifyZbor(Zbor zbor) {
        return null;
    }

    @Override
    public void register(Angajat username) {
        initializeConnection();
        Angajat angajat = username;
        Request req = new Request.Builder().type(RequestType.REGISTER).data(angajat).build();
        sendRequest(req);
        Response response = readResponse();
        if(response.getType()!=ResponseType.OK){
            throw new RuntimeException();
        }
    }

    private void closeConnection() {
        logger.debug("Closing connection");
        finished=true;
        try {
            input.close();
            output.close();
            connection.close();
            client=null;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }

    }




    @Override
    public void addTichet(Tichet tichet) {
        Request req = new Request.Builder().type(RequestType.BUY_TICHET).data(tichet).build();
        sendRequest(req);
        Response response = readResponse();
        if(response.getType()==ResponseType.ERROR){
            String err = response.data().toString();
            throw new RuntimeException(err);
        }
    }


    private Response readResponse() throws RuntimeException {
        Response response=null;
        try{
            response=qresponses.take();
        } catch (InterruptedException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
        return response;
    }


    @Override
    public List<Zbor> getZboruriDataSiDestinatie(LocalDate date, String destinatie) {
        Zbor zbor=new Zbor(date,destinatie);
        Request request = new Request.Builder().type(RequestType.GET_ZBORURI_FILTRATE).data(zbor).build();
        sendRequest(request);
        Response response = readResponse();
        if(response.getType()==ResponseType.ERROR){
            String err = response.data().toString();
            throw new RuntimeException(err);
        }
        List<Zbor> zboruri=(List<Zbor>)response.data();
        return zboruri;
    }

    @Override
    public List<String> getDestinatii() {
        Request request = new Request.Builder().type(RequestType.GET_DESTINATII).build();
        sendRequest(request);
        Response response = readResponse();
        if(response.getType()==ResponseType.ERROR){
            String err = response.data().toString();
            throw new RuntimeException(err);
        }
        List<String> destinatii=(List<String>)response.data();
        return destinatii;
    }

    @Override
    public List<Zbor> getZboruriAvailable() {
        Request request = new Request.Builder().type(RequestType.GET_ZBORURI).build();
        sendRequest(request);
        Response response = readResponse();
        if(response.getType()==ResponseType.ERROR){
            String err = response.data().toString();
            throw new RuntimeException(err);
        }
        List<Zbor> zboruri=(List<Zbor>)response.data();
        return zboruri;
    }

    @Override
    public void logout(Angajat angajat, IAgentiiObserver client) {
        Request request = new Request.Builder().type(RequestType.LOGOUT).data(angajat).build();
        sendRequest(request);
        Response response = readResponse();
        if(response.getType()==ResponseType.ERROR){
            String err = response.data().toString();
            throw new RuntimeException(err);
        }
        closeConnection();
    }

    @Override
    public List<Zbor> getZboruri() {
        return List.of();
    }

    private class ReaderThread implements Runnable{
        public void run() {
            while(!finished){
                try {
                    Object response=input.readObject();
                    logger.debug("response received "+response);
                    if (isUpdate((Response)response)){
                        handleUpdate((Response)response);
                    }else{
                        try {
                            qresponses.put((Response)response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                            logger.error(e.getStackTrace());
                        }
                    }
                } catch (IOException|ClassNotFoundException e) {
                    logger.error("Reading error "+e);
                }
            }
        }
    }

    private void sendRequest(Request request)throws RuntimeException {
        logger.debug("Sending request {} ",request);
        try {
            output.writeObject(request);
            output.flush();
        } catch (IOException e) {
            throw new RuntimeException("Error sending object "+e);
        }

    }


}
