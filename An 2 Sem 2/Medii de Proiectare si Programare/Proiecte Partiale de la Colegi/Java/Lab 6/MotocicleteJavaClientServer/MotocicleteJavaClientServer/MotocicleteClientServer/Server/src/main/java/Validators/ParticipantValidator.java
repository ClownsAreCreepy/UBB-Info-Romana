package Validators;

import Domain.Participant;
import Exceptions.ValidationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ParticipantValidator implements Validator<Participant> {
    private static final Logger logger= LogManager.getLogger();

    @Override
    public void validate(Participant entity) {
        logger.traceEntry("validating participant {}", entity);

        if(entity.getName() == null || entity.getName().equals("")) {
            throw new ValidationException("name is empty");
        }
        if(entity.getEngineCapacity() <= 0){
            throw new ValidationException("engine capacity should be greater than 0");
        }

        logger.traceExit();
    }
}
