package net.redtoast.neet.simulation.files;

import java.util.Optional;
import java.util.UUID;

public record ComputerFileData(String language, String bootPath, UUID uuid, Optional<String> tarPath) {
}
