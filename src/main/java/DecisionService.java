import org.drools.model.codegen.ExecutableModelProject;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.KieRepository;
import org.kie.api.builder.ReleaseId;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.internal.io.ResourceFactory;
import uewroc.iwb.isi.Client;
import uewroc.iwb.isi.CreditDecision;

public class DecisionService {

    KieContainer kieContainer;

    public DecisionService() {
        KieServices kieServices = KieServices.Factory.get();
        KieFileSystem kieFileSystem = kieServices.newKieFileSystem();
        kieFileSystem.write(ResourceFactory.newClassPathResource("rules/credit-rules.drl"));
        KieBuilder kieBuilder = kieServices.newKieBuilder(kieFileSystem);
        kieBuilder.buildAll(ExecutableModelProject.class);
        KieRepository kieRepository = kieServices.getRepository();
        ReleaseId krDefaultReleaseId = kieRepository.getDefaultReleaseId();
        kieContainer = kieServices.newKieContainer(krDefaultReleaseId);
    }

    public void decide(Client client, CreditDecision creditDecision) {
        KieSession kieSession = kieContainer.newKieSession();
        kieSession.insert(client);
        kieSession.setGlobal("creditDecision",creditDecision);
        kieSession.fireAllRules();
    }
}
