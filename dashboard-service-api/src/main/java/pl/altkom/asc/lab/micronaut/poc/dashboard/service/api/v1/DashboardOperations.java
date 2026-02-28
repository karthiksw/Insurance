package pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getagentssalesquery.GetAgentsSalesQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getagentssalesquery.GetAgentsSalesQueryResult;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getsalestrendsquery.GetSalesTrendsQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.getsalestrendsquery.GetSalesTrendsQueryResult;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.gettotalsalesquery.GetTotalSalesQuery;
import pl.altkom.asc.lab.micronaut.poc.dashboard.service.api.v1.queries.gettotalsalesquery.GetTotalSalesQueryResult;

public interface DashboardOperations {

    @PostMapping("/totalsales")
    GetTotalSalesQueryResult queryTotalSales(@RequestBody GetTotalSalesQuery query);

    @PostMapping("/trends")
    GetSalesTrendsQueryResult querySalesTrends(@RequestBody GetSalesTrendsQuery query);

    @PostMapping("/agentssales")
    GetAgentsSalesQueryResult queryAgentsSales(@RequestBody GetAgentsSalesQuery query);

}
