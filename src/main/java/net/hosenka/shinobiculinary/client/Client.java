package net.hosenka.shinobiculinary.client;

import net.hosenka.shinobiculinary.common.Common;
import net.hosenka.shinobiculinary.network.interfaces.IClient;

public class Client extends Common implements IClient {
    public static Client INSTANCE = new Client();
}
