package com.hafizqasim.portfolio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Official Portfolio Backend Service for Hafiz Muhammad Qasim
 * Includes Profile API, 15 Verified Credentials, Business Ventures, CV Download Endpoint & Media Metadata.
 */
@SpringBootApplication
@RestController
@RequestMapping("/api/v1/portfolio")
@CrossOrigin(origins = "*")
public class PortfolioApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortfolioApplication.class, args);
    }

    public record Credential(
            int id,
            String categoryCode,
            String categoryName,
            String issuingAuthority,
            String programDetails,
            String periodOrDate,
            String referenceId
    ) {}

    public record BusinessVenture(
            String code,
            String name,
            String roleOrType,
            String industry,
            String summary,
            List<String> highlights
    ) {}

    public record ContactInquiryRequest(
            String fullName,
            String email,
            String inquiryArea,
            String message
    ) {}

    public record ContactInquiryResponse(
            String status,
            String referenceNumber,
            String receivedAt,
            String confirmationMessage
    ) {}

    private static final List<Credential> VERIFIED_CREDENTIALS = List.of(
            // Category A: Official Council Registration (1)
            new Credential(1, "CAT-A", "Official Council Registration",
                    "Allied Health Professionals Council (AHPC) — Govt. of Pakistan",
                    "Certificate of Allied Health Professionals Registration — Medical Laboratory Technologist (Category B) | ADP Medical Lab Technology, Riphah International University (HEC Affiliated, 2024)",
                    "Valid: 26 Sep 2026 – 26 Sep 2029", "Reg. No.: REG-20260926-16639"),

            // Category B: Hospital Quality Management, Blood Bank & Clinical Experience (3)
            new Credential(2, "CAT-B", "Hospital Quality & Blood Bank",
                    "Noor Al-Shifa Hospital (Blood Bank & Transfusion Services)",
                    "Certificate of Appreciation — Special Commendation for Excellence & Meritorious Service for establishing, setting up, commissioning the Blood Bank, procuring diagnostic instruments, formulating quality documentation & SOPs, implementing clinical safety protocols, and securing BTA licensing.",
                    "Issued: 04 Oct 2026", "Ref: NAS-BB/BTA-APP/2026-089"),

            new Credential(3, "CAT-B", "Hospital Quality & Clinical Lab",
                    "Noor Al-Shifa Hospital (Clinical Laboratory)",
                    "Certificate of Appreciation for completing Standard Operating Procedures (SOPs) training and implementation requirements for MSDS Indicators within the Clinical Laboratory.",
                    "Institutional Award", "Ref: NSH-25-0623"),

            new Credential(4, "CAT-B", "Clinical Laboratory Internship",
                    "Chughtai Institute of Pathology (Chughtai Lab — CAP Accredited), Lahore",
                    "Certificate of Participation for successfully completing a Clinical Laboratory Internship during July 2026.",
                    "Dated: 24 Jul 2026", "CAP Accredited Facility"),

            // Category C: Clinical Laboratory, Biosafety & Research Certifications (6)
            new Credential(5, "CAT-C", "Clinical Laboratory & Biosafety",
                    "Falcon Skills Learning Institute & Hafiz College of Medical Sciences, Okara",
                    "Certificate of Completion — Clinical Biochemistry and Diagnostic Laboratory Skills (1.5 Credit Hours | Grade: B | CPD Approved Provider #788858).",
                    "25 Oct – 25 Dec 2025 (Issued: 01 Jan 2026)", "Cert ID: FSLS-CB-2026-0147 | Student ID: 25FSL-CB197"),

            new Credential(6, "CAT-C", "Clinical Laboratory & Biosafety",
                    "Save a Life Certifications™ by NHCPS (SaveaLife.com)",
                    "Continuing Education Certificate — Bloodborne Pathogens Certification Course (3 Category 2 CME Credits).",
                    "Completed: 01 Feb 2025", "3 Category 2 CME Credits"),

            new Credential(7, "CAT-C", "Workplace & Fire Safety",
                    "Safety Standards Consulting (SMC-Private) Limited",
                    "Certificate of Completion — Fire Safety Management.",
                    "Completed & Issued: 29 Nov 2026", "Cert No.: SSC-CERT-2026-00194 | Verify ID: E960C239CB"),

            new Credential(8, "CAT-C", "Microbiology & Research",
                    "Zambia Association of Microbiology (ZAM)",
                    "Certificate of Participation — 4-Day Microbiology Online Training exploring microbiology in health, environment & research.",
                    "16 – 19 Oct 2026", "International Training"),

            new Credential(9, "CAT-C", "Bioinformatics & R Programming",
                    "BioNexam (SMC Private Limited)",
                    "Certificate of Participation — Two-Week Hands-On Training Program: R Training: From Data to Discovery.",
                    "02 – 10 Oct 2026 (Issued: 12 Oct 2026)", "Ref #: BN/TRG/R/26/07"),

            new Credential(10, "CAT-C", "Rehabilitation & Health Research",
                    "5th International Conference on Rehabilitation Sciences (ICRS) & 2nd ICAHS 2025",
                    "Certificate of Participation — Theme: Community Oriented Outcome Based Research & Practice (12 CPD Points Awarded).",
                    "03 – 05 Oct 2025", "12 CPD Points"),

            // Category D: Leadership, Communication, IT & Foundational Credentials (5)
            new Credential(11, "CAT-D", "IT & Office Management",
                    "Stars College of Computer Sciences (Stars Educational Network), Lahore",
                    "Three-Month Diploma in Office Management (Grade: A).",
                    "15 Jun – 15 Sep 2022 (Dated: 22 Sep 2022)", "Student ID: SCCS-8547"),

            new Credential(12, "CAT-D", "Qur'anic Scholarship",
                    "Wifaq-ul-Madaris Al-Arabia, Pakistan",
                    "Sanad Hifz-ul-Qur'an Al-Kareem — Complete Memorization of the Holy Qur'an with Tajweed (Grade: Jayyid Jiddan / Very Good).",
                    "Issued: 26 May 2015", "Cert No.: 366526 / 41219"),

            new Credential(13, "CAT-D", "Tarbiyah & Qur'anic Studies",
                    "Riphah International University (Tarbiyah Resource Center)",
                    "Certificate of Recognition for completing Half of the Holy Qur'an (Nisf-ul-Qur'an) from Surah Al-Fatiha to Surah Bani Isra'il through Friends of Quran.",
                    "Dated: 28 Oct 2026", "Tarbiyah Resource Center"),

            new Credential(14, "CAT-D", "Public Speaking & Oratory",
                    "Rehbar Islamic Institute",
                    "Sanad-e-Takmeel — Fann-e-Khitabat Course (Public Speaking, Oratory & Stage Communication).",
                    "Dated: May 2026", "Cert No.: RII-FKC-09-0002"),

            new Credential(15, "CAT-D", "Certified Driving",
                    "TEVTA / City Traffic Police Lahore Driving School",
                    "Driving Training Course Certificate — Motor Car / Jeep.",
                    "09 Dec 2021 – 18 Feb 2022 (Issued: 21 Feb 2022)", "Cert No.: 872 | Reg: SHD/DCB-12/2022")
    );

    private static final List<BusinessVenture> BUSINESS_VENTURES = List.of(
            new BusinessVenture("A", "Healthcare Quality Management & PHC Consultancy",
                    "Healthcare Quality Management Consultant", "Healthcare Compliance",
                    "Independent consultancy guidance for PHC compliance, hospital documentation, SOPs, lab QA/QC, and patient safety.",
                    List.of("PHC Compliance Guidance", "SOP Development", "Lab QA/QC & Patient Safety")),
            new BusinessVenture("B", "Omeda Media",
                    "Owner & Founder", "Media and Digital Business",
                    "Media and digital business featuring structured modules for Company Introduction, Services, Projects, Branding, and Portfolio.",
                    List.of("Brand Strategy", "Digital Media", "Structured Portfolio Framework")),
            new BusinessVenture("C", "Biobridge eAcademy",
                    "Founder", "Online Education",
                    "Providing Affordable and Quality Education to Every Student Across Pakistan.",
                    List.of("Biology, Chemistry, Physics, Computer Science, English, Urdu", "Affordable Digital Learning")),
            new BusinessVenture("D", "Gaddiwala Showroom",
                    "Family Business", "Automobile Trading",
                    "Family-operated automobile trading enterprise specializing in transparent used car sales and purchases.",
                    List.of("Used Car Sales", "Used Car Purchase", "Automobile Trading"))
    );

    private final List<ContactInquiryRequest> inquiryLog = new ArrayList<>();

    @GetMapping("/profile")
    public Map<String, Object> getExecutiveProfile() {
        return Map.of(
                "fullName", "Hafiz Muhammad Qasim",
                "headline", "Founder | Entrepreneur | Healthcare Professional",
                "tagline", "Building Opportunities Through Healthcare, Education, Entrepreneurship & Social Impact.",
                "location", "Lahore, Pakistan",
                "phone", "+92-321-4144-195",
                "email", "qj3563541@gmail.com",
                "institution", "Riphah International University, Lahore, Pakistan",
                "ahpcRegistration", "REG-20260926-16639",
                "cvDownloadUrl", "/api/v1/portfolio/cv/download",
                "backgroundSongEmbedUrl", "https://www.youtube.com/embed/NFqzetIVKrQ?start=47&autoplay=1",
                "totalVerifiedCredentials", VERIFIED_CREDENTIALS.size()
        );
    }

    @GetMapping("/cv/download")
    public ResponseEntity<Resource> downloadCv() {
        Path localCv = Path.of("Hafiz_Muhammad_Qasim_CV.pdf");
        Resource resource = Files.exists(localCv)
                ? new FileSystemResource(localCv)
                : new ClassPathResource("static/Hafiz_Muhammad_Qasim_CV.pdf");

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="Hafiz_Muhammad_Qasim_CV.pdf"")
                .body(resource);
    }

    @GetMapping("/credentials")
    public List<Credential> getCredentials(@RequestParam(required = false) String category) {
        if (category == null || category.isBlank() || category.equalsIgnoreCase("ALL")) {
            return VERIFIED_CREDENTIALS;
        }
        return VERIFIED_CREDENTIALS.stream()
                .filter(c -> c.categoryCode().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    @GetMapping("/ventures")
    public List<BusinessVenture> getBusinessVentures() {
        return BUSINESS_VENTURES;
    }

    @PostMapping("/contact")
    public ResponseEntity<ContactInquiryResponse> submitContactInquiry(@RequestBody ContactInquiryRequest request) {
        if (request.fullName() == null || request.fullName().isBlank() ||
            request.email() == null || !request.email().contains("@") ||
            request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new ContactInquiryResponse("ERROR", "N/A", LocalDateTime.now().toString(),
                            "Please provide a valid name, email address, and message.")
            );
        }

        inquiryLog.add(request);
        String refNo = "HMQ-INQ-" + (1000 + inquiryLog.size());
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ContactInquiryResponse("RECEIVED", refNo, LocalDateTime.now().toString(),
                        "Thank you, " + request.fullName() + ". Your inquiry regarding " + request.inquiryArea() + " has been logged.")
        );
    }
}
