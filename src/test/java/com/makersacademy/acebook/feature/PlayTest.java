import com.makersacademy.acebook.feature.BrowserHelper;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.LikeService;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PlayTest {
    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;


    BrowserHelper browserHelper;
    Page page;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
    }

    @AfterEach
    public void tearDown() {
        userRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void oneUserCanChallengeAnotherPlayer(){

    }
}