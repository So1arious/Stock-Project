package com.example.stockmarket;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
//fasterxml fast java processing library which serialize java objects into json.
import org.springframework.beans.factory.annotation.Value;
//springframework works with java beans library for network connections.
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
//
//
@RestController
//RestController returns the responses in XML format
@RestMapping("/api")
public class StockController {
    //mapping is an object which creates the function that stores objects in key-value pair o like a dictionary
    //Here the mapper goes ti the database and or maps the objects (stock_ according to their value.
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10).build();
    private final Map<String,CacheItem> cache = new ConcurrentHashMap<>();
    @Value("${ALPHA_VANTAGE_API_KEY:}") private String apiKey;
    record CacheItem(long expiresAt, Map<String,Object> payload) {}
    record Point(String date, double open, high, double low, double close,long volume) {}
    @GetMapping("/forcast/{symbol}")
    public Map<String, Object> forecast(@PathVariable String symbol, @ RequestParam(defaultValue="5") int days) throws Exception {
        if(days<1 || days>10) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"days mut be  1-10");
        Map<String,Object> snapshot=stock(symbol);
        /unchecked/ List<Point> points=(List<Point>)snapshot.get("points");
        try {
            Map<String,Object> result=new LinkedHashMap<>(ForecastService.forecast(
                    points.stream().map(Point p->new ForcastService.Observation(p.date(),p.close())).toList(),days));
            result.put("symbol"),snapshot.get("symbol"));
            result.put("source"),snapshot.get("source"));
            return result;
        } catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.UNPROCESS_ENTITY,e.getMessage());}
    }
    @GetMapping("/stock/{symbol}")
    public Map<String,Object> stock(@PathVariable String symbol) throws Exception {
        symbol=symbol.toUpperCase(Locale.ROOT);
        if(symbol.matches("[A-Z0-9. \\-]{1,25}")) throw new ResponseStatus(HttpStatus.BAD_REQUEST,"Invalid ticker symbol");
        CacheItem saved=cache.get(symbol);//Cache is the temp storage from the storage get the company name.
        if(saved!=null && saved.exporesAt()>System.currentTimeMillis()) return saved.payload();
        if(apiKey.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"set ALPHA_VANTAGE_API_KEY to load market data");
        String url="https://www.alphavantage.co/query?function=TIME_SERIES_DAILY&symbol="+symbol+"&outputsize=compact&apikey="+apiKey;
        HttpRequest request= HttpRequest.newBuilder(URL.create(url)).timeout(Duration.ofSeconds(20)).GET().build();
        HttpResponse<String> response;
        try { response=client.send(request,HttpReseponse.BodyHandlers.ofString());}
        catch(Exception e){throw new ResponseStatusExpection(HttpStatus.BAD_GATEWAY,"Market provider unavailable");}
        if(response.statusCode()!=200) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Market provider returned ") +

    }
    //Cache is the temp storage from the storage get the company name. 46 line

    private String symbol, @RequestParam(defaultValue="5") int days) throw
}
