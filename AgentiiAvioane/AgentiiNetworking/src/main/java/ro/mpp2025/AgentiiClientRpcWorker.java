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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.List;
import java.util.logging.Level;


public class AgentiiClientRpcWorker implements Runnable, IAgentiiObserver {
    private IAgentiiService server;
    private Socket connection;
    private static Logger logger = LogManager.getLogger(AgentiiClientRpcWorker.class);

    private ObjectInputStream input;
    private ObjectOutputStream output;
    private volatile boolean connected;

    public AgentiiClientRpcWorker(IAgentiiService server, Socket connection) {
        this.server = server;
        this.connection = connection;
        try{
            output = new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input = new ObjectInputStream(connection.getInputStream());
            connected = true;
        } catch (IOException e) {
            logger.error("Eroare la constructo networking");
            logger.error(e.getMessage());
            logger.error(e.getStackTrace());
        }
    }

    public void run(){
        while(connected){
            try{
                Object request = input.readObject();
                logger.debug(request.toString());
                Response response = handleRequest((Request) request);
                if(response != null){
                    sendResponse(response);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            try{
                Thread.sleep(1000);
            }catch(InterruptedException e){
                logger.error(e.getMessage());
            }
        }
        try{
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }

    private static Response okResponse = new Response.Builder().type(ResponseType.OK).build();

    private Response handleRequest(Request request){
        Response response = null;
        if(request.getType()==RequestType.LOGIN){
            logger.debug(request.toString());
            Angajat angajat = (Angajat) request.getData();
            try{
                Angajat angajatNou = server.login(angajat, this);
                System.out.println("Angajat in worker: " + angajatNou.getId());
                return new Response.Builder().type(ResponseType.OK).data(angajatNou).build();
            }catch(Exception e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
                return new Response.Builder().type(ResponseType.ERROR).build();
            }
        }
        if(request.getType() == RequestType.REGISTER){
            logger.debug(request.toString());
            Angajat angajat = (Angajat) request.getData();
            try{
                server.register(angajat);
                return new Response.Builder().type(ResponseType.OK).build();
            }catch(Exception e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
                return new Response.Builder().type(ResponseType.ERROR).build();
            }
        }
        if(request.getType()==RequestType.LOGOUT){
            logger.debug(request.toString());
            Angajat angajat = (Angajat) request.getData();
            try{
                server.logout(angajat, this);
                connected = false;
                return okResponse;
            }catch(Exception e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
                return new Response.Builder().type(ResponseType.ERROR).build();
            }
        }
        if(request.getType()==RequestType.GET_ZBORURI){
            logger.debug(request.toString());
            try{
                List<Zbor> zboruri = server.getZboruriAvailable();
                return new Response.Builder().type(ResponseType.OK).data(zboruri).build();
            }catch(Exception e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
                return new Response.Builder().type(ResponseType.ERROR).build();
            }
        }
        if(request.getType()==RequestType.GET_ZBORURI_FILTRATE){
            logger.debug(request.toString());
            Zbor zbor = (Zbor) request.getData();
            try{
                List<Zbor> zboruri = server.getZboruriDataSiDestinatie(zbor.getDataSiOraPlecarii().toLocalDate(), zbor.getDestinatia());
                return new Response.Builder().type(ResponseType.OK).data(zboruri).build();
            }catch(Exception e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
                return new Response.Builder().type(ResponseType.ERROR).build();
            }
        }
        if(request.getType()==RequestType.BUY_TICHET){
            logger.debug(request.toString());
            Tichet tichet = (Tichet) request.getData();
            try{
                server.addTichet(tichet);
                return okResponse;
            }catch (Exception e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
                return new Response.Builder().type(ResponseType.ERROR).build();
            }
        }
        if(request.getType() == RequestType.GET_DESTINATII){
            logger.debug(request.toString());
            try{
                List<String> destinatii = server.getDestinatii();
                return new Response.Builder().type(ResponseType.OK).data(destinatii).build();
            }catch(Exception e){
                logger.error(e.getMessage());
                logger.error(e.getStackTrace());
                return new Response.Builder().type(ResponseType.ERROR).build();
            }
        }
        return response;
    }


    @Override
    public void tichetCumparat(Tichet tichet) throws RuntimeException {
        Response resp = new Response.Builder().type(ResponseType.BUY_TICHET).data(tichet).build();
        try{
            sendResponse(resp);
        }catch (IOException e){
            logger.error(e.getMessage());
            logger.error(e.getStackTrace());
        }
    }

    private void sendResponse(Response response) throws IOException{
        System.out.println("sending response "+response);
        synchronized (output) {
            output.writeObject(response);
            output.flush();
        }
    }

    @Override
    public void loggedOut() throws RuntimeException {

    }
}
