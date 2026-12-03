package com.lifemate.listener;

import com.lifemate.service.IVoucherOrderService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SeckillVoucherListenerTest {

    @Test
    void delegatesToTransactionalOrderHandler() {
        IVoucherOrderService service = mock(IVoucherOrderService.class);
        SeckillVoucherListener listener = new SeckillVoucherListener(service);

        listener.onMessage("payload");

        verify(service).handleSeckillOrder("payload");
    }
}
