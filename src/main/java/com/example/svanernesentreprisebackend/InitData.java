package com.example.svanernesentreprisebackend;

import  com.example.svanernesentreprisebackend.model.*;
import com.example.svanernesentreprisebackend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class InitData implements CommandLineRunner {

    @Autowired
    private TradeGroupRepository tradeGroupRepository;

    @Autowired
    private JobTypeRepository jobTypeRepository;

    @Autowired
    private TimeEstimateRepository timeEstimateRepository;

    @Autowired
    private InquiryRepository inquiryRepository;

    @Autowired
    private CompletedJobRepository completedJobRepository;

    @Autowired
    private ReferenceRepository referenceRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JobQuestionRepository jobQuestionRepository;

    @Autowired
    private ImageRepository imageRepository;

    // Login til test-admin. Kan overskrives med miljøvariablerne ADMIN_EMAIL og ADMIN_PASSWORD.
    // Standardværdierne er kun til lokal udvikling, fordi repoet er offentligt.
    @Value("${ADMIN_EMAIL:admin@svanerne.dk}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:admin123}")
    private String adminPassword;


    // ... samme for JobType-, TimeEstimate-, Inquiry- og CompletedJobRepository

    @Override
    public void run(String... args) {
        createAdminIfMissing();

        if (tradeGroupRepository.count() > 0) {
            return;
        }

        // Faggrupper og timepriser (kr. pr. time)
        TradeGroup toemrer = createTradeGroup("Tømrer", 500);
        TradeGroup murer = createTradeGroup("Murer", 350);
        TradeGroup maler = createTradeGroup("Maler", 300);
        createTradeGroup("Elektriker", 500);
        createTradeGroup("VVS", 500);

        // Opgavetyper
        JobType klikgulv = createJobType("Nyt klikgulv", "Nyt klikgulv på eksisterende, plant gulv");
        JobType gipsvaeg = createJobType("Gipsvæg", "Ny skillevæg med skelet, isolering og gips på begge sider");
        JobType gulvfliser = createJobType("Gulvfliser i badeværelse", "Gamle fliser fjernes, og der lægges nye standardfliser");
        JobType maling = createJobType("Maling af rum", "Vægge og loft males to gange. Angiv m² væg- og loftflade");
        JobType pudsning = createJobType("Pudsning af væg", "Indvendig murstensvæg pudses til en jævn overflade");
        JobType fuldspartling = createJobType("Fuldspartling", "Vægge fuldspartles, slibes og grundes, klar til maling");

        JobType el = createJobType("El-arbejde", "Elinstallation - kræver besigtigelse");
        JobType vvs = createJobType("VVS-arbejde", "VVS - kræver besigtigelse");

        // Guidede spørgsmål - de afhænger af opgavetypen
        createJobQuestion(klikgulv, "Hvor mange m² gulv skal der lægges?", 1);
        createJobQuestion(klikgulv, "Skal det gamle gulv fjernes først?", 2);
        createJobQuestion(klikgulv, "Hvilken etage ligger rummet på, og er der elevator?", 3);

        createJobQuestion(gipsvaeg, "Hvor mange m² væg skal der sættes op (længde × højde)?", 1);
        createJobQuestion(gipsvaeg, "Skal der være dør eller elinstallationer i væggen?", 2);
        createJobQuestion(gipsvaeg, "Skal væggen gøres klar til maling?", 3);

        createJobQuestion(gulvfliser, "Hvor mange m² gulv skal der lægges fliser på?", 1);
        createJobQuestion(gulvfliser, "Er der tegn på fugt i badeværelset?", 2);
        createJobQuestion(gulvfliser, "Skal afløb eller indretning ændres?", 3);

        createJobQuestion(maling, "Hvor mange m² væg og loft skal males?", 1);
        createJobQuestion(maling, "Er væggene i god stand, eller skal de spartles eller slibes først?", 2);
        createJobQuestion(maling, "Hvor høj er loftshøjden?", 3);

        createJobQuestion(pudsning, "Hvor mange m² væg skal pudses?", 1);
        createJobQuestion(pudsning, "Er der store revner eller meget ujævne områder?", 2);
        createJobQuestion(pudsning, "Er der problemer med fugt i væggen?", 3);

        createJobQuestion(fuldspartling, "Hvor mange m² væg skal fuldspartles?", 1);
        createJobQuestion(fuldspartling, "Er der større skader på væggene?", 2);
        createJobQuestion(fuldspartling, "Skal væggene også males bagefter?", 3);

        createJobQuestion(el, "Hvad skal laves? (fx flytte stikkontakter, nye lamper)", 1);
        createJobQuestion(el, "Hvor mange rum drejer det sig om?", 2);
        createJobQuestion(el, "Er der fri adgang til huset i dagtimerne?", 3);

        createJobQuestion(vvs, "Hvad skal laves? (fx nyt toilet, flytte håndvask)", 1);
        createJobQuestion(vvs, "Hvilket rum drejer det sig om?", 2);
        createJobQuestion(vvs, "Er der fri adgang til huset i dagtimerne?", 3);

        // Standardtider (timer pr. m²)
        // Fra kundeinterviewet: tømrer ca. 1 time pr. m², murer ca. 2 timer pr. m², maler 1 time pr. 2 m²
        createTimeEstimate(klikgulv, toemrer, "m²", 1.0);
        createTimeEstimate(gipsvaeg, toemrer, "m²", 1.0);
        createTimeEstimate(gulvfliser, murer, "m²", 2.0);
        createTimeEstimate(maling, maler, "m²", 0.5);
        createTimeEstimate(pudsning, murer, "m²", 2.0);
        createTimeEstimate(fuldspartling, maler, "m²", 0.5);

        // Tidligere opgaver: firmaets timer på de 6 scenarier fra interviewet
        createCompletedJob(klikgulv, "Klikgulv i værelse, 25 m²", 25, 30, 43500);
        createCompletedJob(gipsvaeg, "Skillevæg 4 × 2,4 m, 9,6 m²", 9.6, 20, 29250);
        createCompletedJob(gulvfliser, "Gulvfliser i badeværelse, 8 m²", 8, 16, 16200);
        // Rum på 5 × 5 m med 2,4 m loftshøjde: 48 m² vægge + 25 m² loft = 73 m²
        createCompletedJob(maling, "Maling af værelse, vægge og loft, 73 m²", 73, 20, 15000);
        createCompletedJob(pudsning, "Pudsning af murstensvæg, 30 m²", 30, 25, 20625);
        createCompletedJob(fuldspartling, "Fuldspartling af vægge, 40 m²", 40, 30, 32250);

        // Referencer (tidligere udførte opgaver, vises på hjemmesiden)
        Reference roskilde = createReference(klikgulv, "Nyt klikgulv i parcelhus",
                "Klikgulv i eg lagt i stue og to værelser, i alt 68 m², inkl. nye fodlister.",
                "Roskilde", 2025, true);
        addImage(roskilde, "/images/references/Reference1-foer.jpg", ImageType.BEFORE, 1);
        addImage(roskilde, "/images/references/Reference1-efter.jpg", ImageType.AFTER, 2);

        Reference frederiksberg = createReference(klikgulv, "Klikgulv i lejlighed",
                "Gammelt tæppe fjernet og nyt klikgulv lagt på 55 m² med trinlydsunderlag.",
                "Frederiksberg", 2024, true);
        addImage(frederiksberg, "/images/references/Reference2-foer.jpg", ImageType.BEFORE, 1);
        addImage(frederiksberg, "/images/references/Reference2-efter.jpg", ImageType.AFTER, 2);
    }

    // Opretter en admin, hvis der ikke allerede findes én med den email.
    // Passwordet hashes med samme PasswordEncoder, som Spring Security bruger ved login.
    private void createAdminIfMissing() {
        if (adminRepository.findByEmail(adminEmail).isPresent()) {
            return;
        }
        Admin admin = new Admin();
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        adminRepository.save(admin);
    }
      
    private void createJobQuestion(JobType jobType, String text, int sortOrder) {
        JobQuestion jobQuestion = new JobQuestion();
        jobQuestion.setJobType(jobType);
        jobQuestion.setText(text);
        jobQuestion.setSortOrder(sortOrder);
        jobQuestionRepository.save(jobQuestion);
    }

    private TradeGroup createTradeGroup(String name, double hourlyRate) {
        TradeGroup tradeGroup = new TradeGroup();
        tradeGroup.setName(name);
        tradeGroup.setHourlyRate(hourlyRate);
        return tradeGroupRepository.save(tradeGroup);
    }

    private JobType createJobType(String title, String description) {
        JobType jobType = new JobType();
        jobType.setTitle(title);
        jobType.setDescription(description);
        return jobTypeRepository.save(jobType);
    }

    private void createTimeEstimate(JobType jobType, TradeGroup tradeGroup, String unit, double hoursPerUnit) {
        TimeEstimate timeEstimate = new TimeEstimate();
        timeEstimate.setJobType(jobType);
        timeEstimate.setTradeGroup(tradeGroup);
        timeEstimate.setUnit(unit);
        timeEstimate.setHoursPerUnit(hoursPerUnit);
        timeEstimateRepository.save(timeEstimate);
    }

    // createJobType og createTimeEstimate er bygget på samme måde

    private void createCompletedJob(JobType jobType, String scope, double quantity, double actualHours, double finalPrice) {
        // En CompletedJob skal have en Inquiry, så vi laver en anonym en
        Inquiry inquiry = new Inquiry();
        inquiry.setJobType(jobType);
        inquiry.setName("Anonym kunde");
        inquiry.setEmail("anonym@svanernesentreprise.dk");
        inquiry.setPhoneNumber("00000000");
        inquiry.setPostalCode("0000");
        inquiry.setDescription(scope);
        inquiry.setInquiryStatus(InquiryStatus.CLOSED);
        inquiry.setConsentDate(LocalDateTime.now());
        inquiry.setCreatedAt(LocalDateTime.now());
        inquiryRepository.save(inquiry);

        CompletedJob completedJob = new CompletedJob();
        completedJob.setInquiry(inquiry);
        completedJob.setScope(scope);
        completedJob.setQuantity(quantity);

// Gemmer det oprindelige forventede tidsforbrug for testopgaven
        double standardHours = 0;

        for (TimeEstimate timeEstimate :
                timeEstimateRepository.findByJobTypeId(inquiry.getJobType().getId())) {

            standardHours = standardHours
                    + quantity * timeEstimate.getHoursPerUnit();
        }

        if (standardHours > 0) {
            completedJob.setStandardHours(standardHours);
        }

        completedJob.setActualHours(actualHours);
        completedJob.setFinalPrice(finalPrice);
        completedJob.setCompletedDate(LocalDate.now());
        completedJobRepository.save(completedJob);


    }

    private Reference createReference(JobType jobType, String title, String description,
                                String city, int year, boolean visible) {
        Reference reference = new Reference();
        reference.setJobType(jobType);
        reference.setTitle(title);
        reference.setDescription(description);
        reference.setCity(city);
        reference.setYear(year);
        reference.setVisible(visible);

        return referenceRepository.save(reference);

    }

    private void addImage(Reference reference, String filePath, ImageType imageType, int sortOrder){

        Image image = new Image();
        image.setFilePath(filePath);
        image.setType(imageType);
        image.setSortOrder(sortOrder);
        image.setReference(reference);
        reference.getImages().add(image);
        imageRepository.save(image);



    }







}
