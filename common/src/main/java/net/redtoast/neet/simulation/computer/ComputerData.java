package net.redtoast.neet.simulation.computer;

import java.util.UUID;

public record ComputerData(UUID uuid, String language, ComputerState state, String crashMessage) {
}
