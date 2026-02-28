package pl.altkom.asc.lab.micronaut.poc.gateway;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getagentssalesquery.GetAgentsSalesQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getagentssalesquery.GetAgentsSalesQueryResult;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getsalestrendsquery.GetSalesTrendsQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getsalestrendsquery.GetSalesTrendsQueryResult;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.gettotalsalesquery.GetTotalSalesQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.gettotalsalesquery.GetTotalSalesQueryResult;
import pl.altkom.asc.lab.micronaut.poc.gateway.client.v1.DashboardGatewayClient;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardGatewayController {

    private final DashboardGatewayClient client;

    public DashboardGatewayController(DashboardGatewayClient client) {
        this.client = client;
    }

    @PostMapping("/totalsales")
    public GetTotalSalesQueryResult queryTotalSales(@RequestBody GetTotalSalesQuery query) {
        return client.queryTotalSales(query);
    }

    @PostMapping("/trends")
    public GetSalesTrendsQueryResult querySalesTrends(@RequestBody GetSalesTrendsQuery query) {
        return client.querySalesTrends(query);
    }

    @PostMapping("/agentssales")
    public GetAgentsSalesQueryResult queryAgentsSales(@RequestBody GetAgentsSalesQuery query) {
        return client.queryAgentsSales(query);
    }
}
