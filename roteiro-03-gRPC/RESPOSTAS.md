1. O endereço do servidor (localhost, IP, grupo multicast) está escrito diretamente no código do cliente? Isso favorece ou prejudica a transparência de localização?

    TCP: Está sim escrito diretamente no código do cliente, isso prejudica a transparência de localzação, pois você está expondo diretamente para o cliente a localização da porta de comunicação.
    UDP: Está sim escrito diretamente no código do cliente, isso prejudica a transparência de localzação, pois você está expondo diretamente para o cliente a localização da porta de comunicação.
    Multicast: Está sim escrito diretamente no código do cliente, isso prejudica a transparência de localzação, pois você está expondo diretamente para o cliente a localização da porta de comunicação.
    WebSocket: Está sim escrito diretamente no código do cliente, isso prejudica a transparência de localzação, pois você está expondo diretamente para o cliente a localização da porta de comunicação.

2. Para “perguntar uma coisa” ao servidor, o cliente precisa montar uma string de texto manualmente (e o servidor precisa interpretá-la/fazer parsing)? Isso é meio-termo, presença ou ausência de transparência de acesso?

    TCP: Sim, precisamos montar uma mensagem manualmente e o servidor precisa fazer o parsing. Isso representa a ausência de transparência de acesso, pois a conversão dos bytes está sendo feita manualmente.
    UDP: Sim, precisamos montar uma mensagem manualmente e o servidor precisa fazer o parsing. Isso representa a ausência de transparência de acesso, pois a conversão dos bytes está sendo feita manualmente.
    Multicast: Sim, precisamos montar uma mensagem manualmente e o servidor precisa fazer o parsing. Isso representa a ausência de transparência de acesso, pois a conversão dos bytes está sendo feita manualmente.
    WebSocket: Sim, precisamos montar uma mensagem manualmente e o servidor precisa fazer o parsing. Isso representa a ausência de transparência de acesso, pois a conversão dos bytes está sendo feita manualmente.

3. O que aconteceria com o cliente se o servidor mudasse de máquina amanhã? Alguma dessas quatro soluções sobreviveria a essa mudança sem alterar o código-fonte do cliente?

    TCP: Eu não conseguiria 
    UDP:
    Multicast: 
    WebSocket: