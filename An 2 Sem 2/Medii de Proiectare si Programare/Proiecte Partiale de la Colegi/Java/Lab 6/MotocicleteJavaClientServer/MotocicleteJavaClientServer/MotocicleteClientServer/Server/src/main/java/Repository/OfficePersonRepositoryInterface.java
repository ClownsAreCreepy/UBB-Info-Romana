package Repository;

import Domain.OfficePerson;

public interface OfficePersonRepositoryInterface extends Repository<Long, OfficePerson>{

    OfficePerson findByName(String name);
}
