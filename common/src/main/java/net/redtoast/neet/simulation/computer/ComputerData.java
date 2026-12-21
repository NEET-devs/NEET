package net.redtoast.neet.simulation.computer;

import net.redtoast.neet.simulation.files.ComputerFileData;

import java.util.Optional;
import java.util.UUID;

public record ComputerData(UUID uuid, ComputerState state, String crashMessage, Optional<ComputerFileData> fileData) {
}
