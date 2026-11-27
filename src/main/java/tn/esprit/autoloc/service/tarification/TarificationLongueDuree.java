package tn.esprit.autoloc.service.tarification;

import org.springframework.stereotype.Service;

@Service("longueDuree")
public class TarificationLongueDuree implements StrategieTarification {

    private static final double REDUCTION = 0.20;

    @Override
    public String code() {
        return "LONGUE_DUREE";
    }

    @Override
    public double calculer(double tarifJournalier, int jours) {
        return tarifJournalier * jours * (1 - REDUCTION);
    }
}
