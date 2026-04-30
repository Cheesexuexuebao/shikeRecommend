package com.meituan.recommend.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meituan.recommend.MeituanRecommendApplication;
import com.meituan.recommend.modules.recommend.dto.OfflineEvaluationReport;
import com.meituan.recommend.modules.recommend.service.OfflineEvaluationService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OfflineEvaluationMain {

    public static void main(String[] args) throws Exception {
        SpringApplication application = new SpringApplication(MeituanRecommendApplication.class);
        application.setWebApplicationType(WebApplicationType.NONE);
        application.setLogStartupInfo(false);
        Map<String, Object> defaults = new HashMap<String, Object>();
        defaults.put("server.port", "0");
        defaults.put("spring.main.banner-mode", "off");
        defaults.put("logging.level.root", "ERROR");
        defaults.put("logging.level.org.springframework", "ERROR");
        defaults.put("logging.level.com.baomidou", "ERROR");
        application.setDefaultProperties(defaults);
        ConfigurableApplicationContext context = application.run(args);
        try {
            String strategy = getArgument(args, "--strategy=", "all");
            Integer topK = Integer.valueOf(getArgument(args, "--topK=", "10"));
            String mode = getArgument(args, "--mode=", "all_positive");

            OfflineEvaluationService evaluationService = context.getBean(OfflineEvaluationService.class);
            List<OfflineEvaluationReport> reports = evaluationService.evaluate(strategy, topK, mode);

            ObjectMapper objectMapper = context.getBean(ObjectMapper.class);
            String result = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(reports);
            String outputPath = getArgument(args, "--output=", "target/offline-eval-" + strategy + "-k" + topK + "-" + mode + ".json");
            File outputFile = new File(outputPath);
            File parent = outputFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Files.write(outputFile.toPath(), result.getBytes(StandardCharsets.UTF_8));
            System.out.println(result);
            System.out.println("Saved to: " + outputFile.getAbsolutePath());
        } finally {
            context.close();
        }
    }

    private static String getArgument(String[] args, String prefix, String defaultValue) {
        if (args == null) {
            return defaultValue;
        }
        for (String arg : args) {
            if (arg != null && arg.startsWith(prefix)) {
                return arg.substring(prefix.length());
            }
        }
        return defaultValue;
    }
}
