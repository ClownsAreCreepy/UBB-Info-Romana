package protocol;

import domain.Sale;
import domain.Show;
import domain.User;
import dtos.SaleSaveDto;
import dtos.SaleUpdateDto;

import java.awt.image.RescaleOp;
import java.time.LocalDate;
import java.util.List;

public class JsonUtils {
    public static Request createNewLoginRequest(User user) {
        Request request = new Request();

        request.setType(RequestType.LOGIN);
        request.setUser(user);
        return request;
    }

    public static Request createNewLogoutRequest(User user) {
        Request request = new Request();

        request.setType(RequestType.LOGOUT);
        request.setUser(user);
        return request;
    }

    public static Request createNewGetShowsRequest() {
        Request request = new Request();

        request.setType(RequestType.GET_SHOWS);
        return request;
    }

    public static Request createNewGetSalesRequest() {
        Request request = new Request();

        request.setType(RequestType.GET_SALES);
        return request;
    }

    public static Request createNewGetShowsByDateRequest(LocalDate date) {
        Request request = new Request();

        request.setType(RequestType.GET_SHOWS_BY_DATE);
        request.setDate(date);
        return request;
    }

    public static Request createNewSaveSaleRequest(SaleSaveDto sale) {
        Request request = new Request();

        request.setType(RequestType.SAVE_SALE);
        request.setSaleSaveDto(sale);
        return request;
    }

    public static Request createNewUpdateSaleRequest(SaleUpdateDto sale) {
        Request request = new Request();

        request.setType(RequestType.UPDATE_SALE);
        request.setSaleUpdateDto(sale);
        return request;
    }



    public static Response createNewOkResponse() {
        Response response = new Response();

        response.setType(ResponseType.OK);
        return response;
    }

    public static Response createNewErrResponse(String message) {
        Response response = new Response();

        response.setType(ResponseType.ERR);
        response.setErrorMessage(message);
        return response;
    }

    public static Response createNewGetShowsResponse(List<Show> shows) {
        Response response = new Response();

        response.setType(ResponseType.GET_SHOWS);
        response.setShows(shows);
        return response;
    }

    public static Response createNewGetSalesResponse(List<Sale> sales) {
        Response response = new Response();

        response.setType(ResponseType.GET_SALES);
        response.setSales(sales);
        return response;
    }

    public static Response createNewGetShowsByDateResponse(List<Show> shows) {
        Response response = new Response();

        response.setType(ResponseType.GET_SHOWS_BY_DATE);
        response.setShowsByDate(shows);
        return response;
    }

    public static Response createNewLoginResponse(User user){
        Response response = new Response();

        response.setType(ResponseType.LOGIN);
        response.setUser(user);
        return response;
    }

    public static Response createUpdateSaleResponse(SaleUpdateDto dto) {
        Response response = new Response();

        response.setType(ResponseType.UPDATE_SALE);
        response.setSaleUpdateDto(dto);
        return response;
    }

    public static Response createSaveSaleResponse(Sale sale) {
        Response response = new Response();

        response.setType(ResponseType.SAVE_SALE);
        response.setSale(sale);
        return response;
    }
}
