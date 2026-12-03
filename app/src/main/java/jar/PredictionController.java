package jar;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PredictionController {

    @PostMapping("/predict")
    public ResponseEntity<?> predict(@RequestParam("image") MultipartFile image) {

        if (image.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "No image uploaded"));
        }

        try {
            File tempFile = File.createTempFile("crop_", ".jpg");
            image.transferTo(tempFile);

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "C:\\Users\\User\\Desktop\\CropAI-AI\\venv\\Scripts\\python.exe",
                    "C:\\Users\\User\\Desktop\\CropAI-AI\\Model\\predict.py",
                    tempFile.getAbsolutePath()
            );

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            StringBuilder output = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            int exitCode = process.waitFor();

            tempFile.delete();

            if (exitCode != 0) {
                return ResponseEntity.internalServerError()
                        .body(Map.of("error", output.toString()));
            }

            return ResponseEntity.ok(
                    Map.of(
                            "prediction", output.toString().trim()
                    )
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}