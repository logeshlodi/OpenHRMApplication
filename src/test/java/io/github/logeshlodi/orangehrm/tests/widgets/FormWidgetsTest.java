package io.github.logeshlodi.orangehrm.tests.widgets;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.AddEmployeePage;
import io.github.logeshlodi.orangehrm.tests.BaseTest;

/**
 * PIM > Add Employee: text boxes, a photo upload, the "Create Login Details" switch and the
 * Enabled / Disabled radio buttons. Nothing is saved.
 */
public class FormWidgetsTest extends BaseTest {

    @Test(groups = {"ui", "widgets"}, description = "Upload a photo: the page shows it before saving")
    public void uploadAPhoto() throws IOException {
        AddEmployeePage page = loginAsAdmin().sideMenu().openPim().add();
        String defaultPhoto = page.photoAddress();

        page.choosePhoto(smallPicture());

        assertThat(page.photoAddress()).isNotEqualTo(defaultPhoto).startsWith("data:image");
    }

    @Test(groups = {"ui", "widgets"}, description = "Text boxes, a switch and radio buttons")
    public void switchAndRadioButtons() {
        AddEmployeePage page = loginAsAdmin().sideMenu().openPim().add().typeName("Practice", "Only", "Learner");
        assertThat(page.firstName()).isEqualTo("Practice");
        assertThat(page.employeeId()).as("filled in by OrangeHRM").isNotBlank();
        assertThat(page.loginFieldsShown()).isFalse();

        page.switchOnLoginDetails();
        assertThat(page.loginFieldsShown()).isTrue();
        assertThat(page.isStatusChosen("Enabled")).as("the default").isTrue();

        page.chooseStatus("Disabled");
        assertThat(page.isStatusChosen("Disabled")).isTrue();
        assertThat(page.isStatusChosen("Enabled")).isFalse();
    }

    /** A 60 x 60 PNG made on the spot, so the repository holds no binary test file. */
    private static Path smallPicture() throws IOException {
        BufferedImage image = new BufferedImage(60, 60, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(new Color(0x2E, 0x7D, 0x32));
        g.fillRect(0, 0, 60, 60);
        g.dispose();
        Path file = Files.createDirectories(Path.of("target", "uploads")).resolve("practice-photo.png");
        ImageIO.write(image, "png", file.toFile());
        return file;
    }
}
