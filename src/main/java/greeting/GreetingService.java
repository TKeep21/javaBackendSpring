package greeting;

import io.IoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import user.User;


@Service
public class GreetingService {

    private final IoService ioService;
    private final User user;

    public GreetingService(IoService ioService, @Value("${app.user}") User user) {
        this.ioService = ioService;
        this.user = user;
    }

    public void greet() {
        ioService.println("Hello, " + user.getForm().getDisplayValue() + " " + user.getName());
    }
}
