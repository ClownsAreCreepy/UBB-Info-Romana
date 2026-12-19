package domain.validators;

import domain.Sale;

public class SaleValidator implements Validator<Sale>{
    @Override
    public void validate(Sale entity) throws ValidationException {
        StringBuilder erori = new StringBuilder();

        if(entity.getClientName().isEmpty())
            erori.append("Numele clientului nu poate fi vid!");

        if(entity.getNumberOfSeats() > entity.getShow().getNumberOfAvailableSeats())
            erori.append("Au fost selectate prea multe locuri!\n");

        if(entity.getNumberOfSeats() <= 0)
            erori.append("Numar de locuri invalid!\n");

        if(!erori.isEmpty())
            throw new ValidationException(erori.toString());
    }
}
