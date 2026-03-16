import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class APODFetcher {

    public static void main(String[] args) {
        try {
            String apiKey = "58mnhhljtkFg1wZrM3HgWOz6V1TaavkZB0CCDTFW";
            String urlString = "https://api.nasa.gov/planetary/apod?api_key=" + apiKey;

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(conn.getInputStream()));

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            conn.disconnect();

            String json = response.toString();

            String date = extract(json, "date");
            String title = extract(json, "title");
            String mediaType = extract(json, "media_type");
            String explanation = extract(json, "explanation");
            String imageUrl = extract(json, "url");
            String copyright = extract(json, "copyright");

            if (copyright == null) copyright = "";

            int explanationLength = (explanation == null) ? 0 : explanation.length();

            File file = new File("apod_data.csv");
            boolean newFile = !file.exists();


            if (file.exists()) {
                BufferedReader checkReader = new BufferedReader(new FileReader(file));
                String existingLine;
                while ((existingLine = checkReader.readLine()) != null) {
                    if (existingLine.startsWith(date + ",")) {
                        System.out.println("Entry for " + date + " already exists.");
                        checkReader.close();
                        return;
                    }
                }
                checkReader.close();
            }

            FileWriter writer = new FileWriter(file, true);

            if (newFile) {
                writer.append("date,media_type,title,explanation_length,url,copyright\n");
            }

            writer.append(date).append(",")
                    .append(mediaType).append(",")
                    .append("\"").append(safe(title)).append("\",")
                    .append(String.valueOf(explanationLength)).append(",")
                    .append("\"").append(safe(imageUrl)).append("\",")
                    .append("\"").append(safe(copyright)).append("\"\n");

            writer.close();

            System.out.println("Saved entry for: " + date);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static String extract(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return null;

        start += search.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return null;

        return json.substring(start, end);
    }


    public static String safe(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}