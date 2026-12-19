package protocol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import domain.Sale;
import domain.Show;
import domain.User;
import dtos.SaleSaveDto;
import dtos.SaleUpdateDto;
import exceptions.CommunicationException;
import exceptions.GeneralPurposeException;
import interfaces.MusicFestivalServices;
import interfaces.Observer;
import interfaces.ObserverMethodType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.JsonDateConverter;
import utils.JsonTimeConverter;
import utils.HashingUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Proxy implements MusicFestivalServices {
    private String host;
    private int port;

    private Observer client; //controller-ul aferent

    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    private static Logger logger = LogManager.getLogger(Proxy.class);

    public Proxy(String host, int port) {
        this.host = host;
        this.port = port;

        qresponses = new LinkedBlockingQueue<>();
    }

    private void initializeConnection() {
        logger.traceEntry();

        try {
            gsonFormatter = new GsonBuilder()
                    .registerTypeAdapter(LocalDateTime.class, new JsonTimeConverter())
                    .registerTypeAdapter(LocalDate.class, new JsonDateConverter())
                    .create();
            connection=new Socket(host,port);
            output=new PrintWriter(connection.getOutputStream());
            output.flush();
            input=new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished=false;
            startReader();
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }

    private boolean isUpdate(Response response){
        if(response.getType().equals(ResponseType.UPDATE_SALE) || response.getType().equals(ResponseType.SAVE_SALE))
            return true;

        return false;
    }

    private void handleUpdate(Response response) {
        logger.traceEntry();
        logger.debug(response.getType());

        if(response.getType().equals(ResponseType.UPDATE_SALE)) {
            SaleUpdateDto dto = response.getSaleUpdateDto();
            List<Integer> date = List.of(dto.getId(), dto.getNewNumberOfSeats());
            logger.debug("Update: " + dto.getId() + ": " + dto.getNewNumberOfSeats());

            client.update(ObserverMethodType.UPDATE_SALE, date);
        }
        else if(response.getType().equals(ResponseType.SAVE_SALE)) {
            Sale sale = response.getSale();
            logger.debug("Saving sale!");
            client.update(ObserverMethodType.SAVE_SALE, sale);
        }

        logger.traceExit();
    }

    private class ReaderThread implements Runnable{
        public void run() {
            logger.debug("Intram in thread ca sa citim");
            while(!finished){
                try {
                    String responseLine=input.readLine();
                    logger.debug("response received {}",responseLine);
                    Response response=gsonFormatter.fromJson(responseLine, Response.class);
                    if (isUpdate(response)){
                        handleUpdate(response);
                    }else{
                        try {
                            qresponses.put(response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                            logger.error(e.getStackTrace());
                        }
                        catch (NullPointerException e) { //lipita cu scoth si scuipat
                            logger.debug("Empty response");
                        }
                    }
                } catch (IOException e) {
                    logger.error("Reading error "+e);
                }
            }
        }
    }

    private void startReader(){
        Thread tw=new Thread(new ReaderThread());
        tw.start();
    }

    private void sendRequest(Request request) {
        logger.traceEntry();

        String reqLine=gsonFormatter.toJson(request);
        logger.debug(reqLine);
        try {
            output.println(reqLine);
            output.flush();
        } catch (Exception e) {
            throw new CommunicationException("Error sending object "+e);
        }

        logger.traceExit();
    }

    private Response readResponse() {
        logger.traceEntry();

        Response response=null;
        try{
            response=qresponses.take();

        } catch (InterruptedException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }

        logger.traceExit();
        return response;
    }

    @Override
    public User login(String username, String password, Observer window) {
        logger.traceEntry();

        initializeConnection();
        String encryptedPassword = HashingUtils.getHashString(password);
        User user = new User(-1, username, encryptedPassword);
        Request request = JsonUtils.createNewLoginRequest(user);
        sendRequest(request);

        Response response = readResponse();
        if(response.getType().equals(ResponseType.LOGIN)) {
            this.client = window; //ne-am logat cu succes, iar acum proxy-ul de aici se va ocupa de window-ul din care
            //apelam asta <-> cred

            logger.traceExit(user);
            return response.getUser();
        }
        else {
            String err = response.getErrorMessage();
            closeConnection();

            logger.traceExit();
            throw  new GeneralPurposeException(err);
        }
    }

    @Override
    public void logout(User user, Observer window) {
        Request request = JsonUtils.createNewLogoutRequest(user);
        sendRequest(request);
        closeConnection();

        Response response = readResponse();
        if(response.getType().equals(ResponseType.ERR)) {
            throw new GeneralPurposeException(response.getErrorMessage());
        }
    }

    @Override
    public User findUserByUsername(String username) {
        return null;
    }

    @Override
    public Iterable<Show> findAllShows() {
        Request request = JsonUtils.createNewGetShowsRequest();
        sendRequest(request);

        Response response = readResponse(); //am cerut userii si ii vom si primi :))
        return response.getShows();
    }

    @Override
    public Iterable<Sale> findAllSales() {
        Request request = JsonUtils.createNewGetSalesRequest();
        sendRequest(request);

        Response response = readResponse();
        return response.getSales();
    }

    @Override
    public List<Show> findAllShowsByDate(LocalDate date) {
        Request request = JsonUtils.createNewGetShowsByDateRequest(date);
        sendRequest(request);

        Response response = readResponse();
        return response.getSalesByDate();
    }

    @Override
    public void saveSale(String clientName, int numberOfSeats, int idShow) {
        Request request = JsonUtils.createNewSaveSaleRequest(new SaleSaveDto(clientName, numberOfSeats, idShow));
        sendRequest(request);

        Response response = readResponse();
        if(response.getType().equals(ResponseType.ERR)) {
            throw new GeneralPurposeException(response.getErrorMessage());
        }
    }

    @Override
    public void updateSaleNumberOfSeats(int saleId, int newNumberOfSeats) {
        Request request = JsonUtils.createNewUpdateSaleRequest(new SaleUpdateDto(saleId, newNumberOfSeats));
        sendRequest(request);

        Response response = readResponse();
        if(response.getType().equals(ResponseType.ERR)){
            throw new GeneralPurposeException(response.getErrorMessage());
        }
    }

    private void closeConnection() {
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
}

