package command;

import fileio.CommandInput;

/**
 * Builds the right Command subclass based on the "command" field from the input.
 */
public final class CommandFactory {

    private CommandFactory() {
    }

    /**
     * @param input the command read from the input file
     * @return the command object, or null if the command is not known
     */
    public static Command createCommand(final CommandInput input) {
        switch (input.getCommand()) {
            case "startImport":
                return new StartImportCommand(input);
            case "stopImport":
                return new StopImportCommand(input);
            case "import":
                return new ImportCommand(input);
            case "patch":
                return new PatchCommand(input);
            case "get":
                return new GetCommand(input);
            default:
                return null;
        }
    }
}
