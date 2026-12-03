package com.lifemate.listener;

import com.lifemate.service.IVoucherOrderService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SeckillCancelListenerTest {

    @Test
    void delegatesToRedisCompensationHandler() {
        IVoucherOrderService service = mock(IVoucherOrderService.class);
        SeckillCancelListener listener = new SeckillCancelListener(service);

        listener.onMessage("payload");

        verify(service).handleSeckillCancel("payload");
    }
}
