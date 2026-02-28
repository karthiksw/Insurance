package pl.altkom.asc.lab.micronaut.poc.gateway.client.v1;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.DashboardOperations;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getagentssalesquery.GetAgentsSalesQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getagentssalesquery.GetAgentsSalesQueryResult;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getsalestrendsquery.GetSalesTrendsQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getsalestrendsquery.GetSalesTrendsQueryResult;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.gettotalsalesquery.GetTotalSalesQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.gettotalsalesquery.GetTotalSalesQueryResult;

@Component
public class DashboardGatewayClient implements DashboardOperations {

    private final RestTemplate restTemplate;

    public DashboardGatewayClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public GetTotalSalesQueryResult queryTotalSales(GetTotalSalesQuery query) {
        try {
            return restTemplate.postForObject("http://dashboard-service/dashboard/totalsales", query, GetTotalSalesQueryResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public GetSalesTrendsQueryResult querySalesTrends(GetSalesTrendsQuery query) {
        try {
            return restTemplate.postForObject("http://dashboard-service/dashboard/trends", query, GetSalesTrendsQueryResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public GetAgentsSalesQueryResult queryAgentsSales(GetAgentsSalesQuery query) {
        try {
            return restTemplate.postForObject("http://dashboard-service/dashboard/agentssales", query, GetAgentsSalesQueryResult.class);
        } catch (Exception e) {
            return null;
        }
    }
}
