package io.nekohasekai.sagernet.root;

import io.nekohasekai.sagernet.root.IAutoRedirectHandler;
import io.nekohasekai.sagernet.root.IAutoRedirectSession;

interface IRootService {
    void destroy() = 16777114;

    IAutoRedirectSession startAutoRedirect(in byte[] options, IAutoRedirectHandler handler) = 1;
}
