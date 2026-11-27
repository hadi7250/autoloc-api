package tn.esprit.autoloc.service.tarification;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Contexte du patron Strategy.
 * Spring injecte ici TOUS les beans de type StrategieTarification ; le contexte
 * les indexe par leur code metier (et non par le nom du bean Spring), ce qui rend
 * l'API tolerante a la casse et aux separateurs (LONGUE_DUREE, longue-duree...).
 */
@Service
public class TarificationService {

    private static final Pattern SEPARATEURS = Pattern.compile("[^A-Za-z0-9]");

    private final Map<String, StrategieTarification> strategies;
    private final Set<String> codes;

    public TarificationService(List<StrategieTarification> strategies) {
        Map<String, StrategieTarification> index = new LinkedHashMap<>();
        Set<String> codesDisponibles = new LinkedHashSet<>();
        for (StrategieTarification strategie : strategies) {
            index.put(cle(strategie.code()), strategie);
            codesDisponibles.add(strategie.code());
        }
        this.strategies = Collections.unmodifiableMap(index);
        this.codes = Collections.unmodifiableSet(codesDisponibles);
    }

    public double calculer(String type, double tarifJournalier, int jours) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Le type de tarification est obligatoire.");
        }
        if (tarifJournalier <= 0) {
            throw new IllegalArgumentException("Le tarif journalier doit etre strictement positif.");
        }
        if (jours <= 0) {
            throw new IllegalArgumentException("Le nombre de jours doit etre strictement positif.");
        }

        StrategieTarification strategie = strategies.get(cle(type));
        if (strategie == null) {
            throw new IllegalArgumentException("Type de tarification inconnu : " + type
                    + ". Valeurs possibles : " + String.join(", ", codes) + ".");
        }
        return strategie.calculer(tarifJournalier, jours);
    }

    public Set<String> typesDisponibles() {
        return codes;
    }

    /** Cle canonique : sans separateurs, en majuscules. */
    private static String cle(String valeur) {
        return SEPARATEURS.matcher(valeur).replaceAll("").toUpperCase(Locale.ROOT);
    }
}
