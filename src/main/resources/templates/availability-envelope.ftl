<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:pos="http://disim.univaq.it/services/postingservice">
    <soapenv:Header/>
    <soapenv:Body>
        <pos:availabilityRequest>
            <pos:applicant>
                <pos:name>${user.name}</pos:name>
                <pos:surname>${user.surname}</pos:surname>
                <pos:taxCode>${user.taxCode}</pos:taxCode>
                <pos:address>${user.address}</pos:address>
                <pos:city>${user.city}</pos:city>
                <pos:zip>${user.zipCode}</pos:zip>
                <pos:email>${user.email}</pos:email>
            </pos:applicant>
            <pos:posting>
                <pos:posterFormat>${posterFormat}</pos:posterFormat>
                <#list selectedZonesList.elements() as zone>
                    <pos:zone>
                        <pos:id>${zone.prop("id").numberValue()?int}</pos:id>
                        <pos:city>${zone.prop("city").stringValue()}</pos:city>
                    </pos:zone>
                </#list>
            </pos:posting>
        </pos:availabilityRequest>
    </soapenv:Body>
</soapenv:Envelope>