Punkt wejściowy: 

ScheduledTask
    -> stooqScrapingService
        -> scrapeStooqNews(int)
        - storeDoc
        - extractLimit
        - extractListData
        while
            -> scrapeAndSaveStooqNews