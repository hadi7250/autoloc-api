package tn.esprit.autoloc.service.tarification;

import org.springframework.stereotype.Service;

@Service("standard")
public class TarificationStandard implements StrategieTarification {

    @Override
    public String code() {
        return "STANDARD";
    }

    @Override
    public double calculer(double tarifJournalier, int jours) {
        return tarifJournalier * jours;
    }
}
