package com.example.demo.service.workOrder;

import com.example.demo.models.Band;
import com.example.demo.models.PreviewJobOrder;
import com.example.demo.repository.PreviewJobOrderRepository;
import com.example.demo.service.pand.BandsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;

@Service
public class PreviewJobOrderService {

    @Autowired
    BandsService bandsService;

    @Autowired
    PreviewJobOrderRepository previewJobOrderRepository;

    @RequestScope
    public PreviewJobOrder savePreviewBandToJobOrder(PreviewJobOrder bandsToJobOrder)  {

        Band band = bandsService.getBandByBandCode(bandsToJobOrder.getPandCode(), bandsToJobOrder.getProjectProfileId());

        double total;
        DecimalFormat df = new DecimalFormat("#.###");

        if (bandsToJobOrder.getUnit().equals("M2")) {
            total = (Double.parseDouble(bandsToJobOrder.getHeight()) * Double.parseDouble(bandsToJobOrder.getWidth()) * (bandsToJobOrder.getQuantity() * Double.parseDouble(bandsToJobOrder.getRepetition()))) / 10000;
        } else if (bandsToJobOrder.getUnit().equals("LM")) {
            total = (Double.parseDouble(bandsToJobOrder.getHeight()) * (bandsToJobOrder.getQuantity() * Double.parseDouble(bandsToJobOrder.getRepetition()))) / 100;
        } else {
            total = bandsToJobOrder.getQuantity() * Double.parseDouble(bandsToJobOrder.getRepetition());
        }

        if (total > band.getRestQuantity()) {
            bandsToJobOrder.setFlag(1);
            bandsToJobOrder.setMessage(" Quantity Exceeds The Main Quantity In Band: " + band.getBandCode());
            return bandsToJobOrder;
        }

        Date dNow = new Date();
        SimpleDateFormat ft =
                new SimpleDateFormat("hh:mm:ss a");
        bandsToJobOrder.setJobOrderTime(ft.format(dNow));

        long leastSigBits = System.currentTimeMillis();
        long mostSigBits = Instant.now().getEpochSecond();

        UUID uuid = new UUID(mostSigBits, leastSigBits);

        bandsToJobOrder.setUniqueId(uuid.toString());
        bandsToJobOrder.setTotal(df.format(total));
        bandsToJobOrder.setMainTotal(df.format(total));
        bandsToJobOrder.setMainQuantity(bandsToJobOrder.getQuantity());
        bandsToJobOrder.setQuantity(bandsToJobOrder.getQuantity() * Double.parseDouble(bandsToJobOrder.getRepetition()));


        previewJobOrderRepository.save(bandsToJobOrder);

        return bandsToJobOrder;
    }
}
