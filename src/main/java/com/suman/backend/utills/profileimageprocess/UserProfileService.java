package com.suman.backend.utills.profileimageprocess;

import com.suman.backend.entity.User;
import com.suman.backend.repository.UserRepository;
import com.suman.backend.utills.ImageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Service
@RequiredArgsConstructor
public class UserProfileService {
    private final UserRepository userRepository;
    private final ImageUtils imageUtils;

    public void uploadProfilePic(String id,MultipartFile file) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            // 1. Delete old avatar
            if (user.getProfileImagePath() != null) {
                Path oldPath = Paths.get(user.getProfileImagePath());
                Files.deleteIfExists(oldPath);
            }

            // 2. Read uploaded image
            BufferedImage originalImage =
                    ImageIO.read(file.getInputStream());

            if (originalImage == null) {
                throw new RuntimeException("Invalid image file");
            }

            // 3. Resize + circular
            BufferedImage resized =
                    imageUtils.resizeImage(originalImage, PhotoDimension.SMALL, true);

            BufferedImage circular =
                    ImageUtils.makeImageCircular(resized);

            // 4. Save new image
            Path avatarDir = Paths.get("avatars");
            Files.createDirectories(avatarDir);

            String fileName = user.getId() + ".png";
            Path newPath = avatarDir.resolve(fileName);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(circular, "png", baos);

            Files.write(newPath, baos.toByteArray());
            // 5. Update DB
            user.setProfileImagePath(newPath.toString());
            userRepository.save(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload profile picture", e);
        }
    }
}
