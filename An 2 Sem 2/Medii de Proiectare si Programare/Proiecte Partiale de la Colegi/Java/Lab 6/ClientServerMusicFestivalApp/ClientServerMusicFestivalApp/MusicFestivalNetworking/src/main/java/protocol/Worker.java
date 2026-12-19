package protocol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import domain.Sale;
import domain.Show;
import domain.User;
import domain.validators.ValidationException;
import dtos.SaleSaveDto;
import dtos.SaleUpdateDto;
import exceptions.ServiceException;
import interfaces.MusicFestivalServices;
import interfaces.Observer;
import interfaces.ObserverMethodType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.JsonDateConverter;
import utils.JsonTimeConverter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Worker implements Observer, Runnable {
    private MusicFestivalServices server;
    private Socket connection;

    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private volatile boolean connected;

    private static Logger logger = LogManager.getLogger(Worker.class);

    public Worker(MusicFestivalServices server, Socket connection) {
        this.server = server;
        this.connection = connection;

        gsonFormatter = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new JsonTimeConverter())
                .registerTypeAdapter(LocalDate.class, new JsonDateConverter())
                .create();
        try{
            output=new PrintWriter(connection.getOutputStream());
            input=new BufferedReader(new InputStreamReader(connection.getInputStream()));
            connected=true;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }

    private Response handleRequest(Request request) {
        logger.traceEntry();
        logger.debug(request.getType());

        if(request.getType().equals(RequestType.LOGIN)) {
            User data = request.getUser();
            try{
                var user = server.login(data.getUsername(), data.getPassword(), this);

                logger.traceExit();
                return JsonUtils.createNewLoginResponse(user);
            }
            catch(ServiceException e) {
                connected = false;
                return JsonUtils.createNewErrResponse(e.getMessage());
            }

        }

        if(request.getType().equals(RequestType.LOGOUT)) {
            User data = request.getUser();
            try {
                connected = false;
                server.logout(data, this);

                logger.traceExit();
                return JsonUtils.createNewOkResponse();
            }
            catch(ServiceException e){
                return JsonUtils.createNewErrResponse(e.getMessage());
            }
        }

        if(request.getType().equals(RequestType.GET_SHOWS)) {
            var shows = server.findAllShows();
            List<Show> showList = new ArrayList<>();
            shows.forEach(showList::add);

            Response response = JsonUtils.createNewGetShowsResponse(showList);
            return response;
        }

        if(request.getType().equals(RequestType.GET_SALES)) {
            var sales = server.findAllSales();
            List<Sale> saleList = new ArrayList<>();
            sales.forEach(saleList::add);

            Response response = JsonUtils.createNewGetSalesResponse(saleList);
            return response;
        }

        if(request.getType().equals(RequestType.GET_SHOWS_BY_DATE)) {
            var date = request.getDate();
            List<Show> showList = server.findAllShowsByDate(date);

            return JsonUtils.createNewGetShowsByDateResponse(showList);
        }

        if(request.getType().equals(RequestType.UPDATE_SALE)) {
            var dto = request.getSaleUpdateDto();
            int saleId = dto.getId();
            int newNumberOfSeats = dto.getNewNumberOfSeats();

            try {
                server.updateSaleNumberOfSeats(saleId, newNumberOfSeats);
            }
            catch (ServiceException ex) {
                return JsonUtils.createNewErrResponse(ex.getMessage());
            }
            catch(ValidationException ex) {
                return JsonUtils.createNewErrResponse(ex.getMessage());
            }

            return JsonUtils.createNewOkResponse();
        }

        if(request.getType().equals(RequestType.SAVE_SALE)) {
            SaleSaveDto dto = request.getSaleSaveDto();
            try{
                server.saveSale(dto.getClientName(), dto.getNumberOfSeats(), dto.getShowId());
            }
            catch(ValidationException ex) {
                return JsonUtils.createNewErrResponse(ex.getMessage());
            }
            catch(ServiceException ex) {
                return JsonUtils.createNewErrResponse(ex.getMessage());
            }

            return JsonUtils.createNewOkResponse();
        }

        return null;
    }

    private void sendResponse(Response response) {
        logger.traceEntry();

        String responseLine=gsonFormatter.toJson(response);
        logger.debug("Sending response " + responseLine);
        synchronized (output) { //facem asta ca sa nu asteptam IO-ul?
            output.println(responseLine);
            output.flush();
        }

        logger.traceExit();
    }

    public void run() {
        logger.traceEntry();

        while(connected){
            try {
                String requestLine=input.readLine(); //citim request-ul
                Request request=gsonFormatter.fromJson(requestLine, Request.class); //creem obiectul din json

                Response response=handleRequest(request);

                if (response!=null){
                    sendResponse(response);
                }
            } catch (IOException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            logger.error("Error "+e);
        }

        logger.traceExit();
    }

    @Override
    public void update(ObserverMethodType type, Object data) {
        if(type.equals(ObserverMethodType.UPDATE_SALE)) {
            List<Integer> unboxedData = (List<Integer>)data;
            Response response = JsonUtils.createUpdateSaleResponse(new SaleUpdateDto(unboxedData.get(0), unboxedData.get(1)));

            sendResponse(response);
        }
        else if(type.equals(ObserverMethodType.SAVE_SALE)) {
            Response response = JsonUtils.createSaveSaleResponse((Sale)data);
            sendResponse(response);
        }
    }
}
