package com.example.loveandpositivity.data

/** Bibliothèque locale de messages originaux en français (13 par catégorie). */
object MessageLibrary {
    /**
     * À incrémenter à chaque ajout ou modification de messages intégrés.
     * App synchronise les nouveautés une seule fois par version.
     */
    const val VERSION = 2

    val data: Map<MsgCategory, List<String>> = mapOf(
        MsgCategory.LOVE to listOf(
            "Chaque battement de mon cœur murmure ton prénom. ❤️",
            "Avec toi, même le silence est une belle conversation.",
            "Tu es ma plus belle habitude et mon plus doux hasard.",
            "Je t'aime pour ce que tu es, et pour ce que je deviens près de toi.",
            "Ton sourire éclaire mes journées mieux que n'importe quel soleil. ☀️",
            "L'amour rend les journées ordinaires extraordinaires.",
            "Si je devais tout recommencer, je te choisirais encore, mille fois.",
            "Tu es la maison que mon cœur a toujours cherchée. 🏡",
            "Mon cœur te souhaite tout le bonheur du monde. ❤️",
            "Rien n'est plus doux que de savoir que tu existes.",
            "Je pense à toi, et le monde devient soudain plus tendre.",
            "Entre mille étoiles, c'est toi que mon cœur regarde. ✨",
            "Merci d'être ma paix, ma joie et mon refuge."
        ),
                MsgCategory.ROMANTIQUE to listOf(
            "Je veux t’aimer pleinement, sans me perdre, et construire avec toi une relation où chacun peut rester lui-même.",
            "Je te choisis chaque jour, pas par habitude, mais parce que mon cœur a encore envie d’avancer à tes côtés.",
            "Ne doute jamais de ta place dans mon cœur : tu comptes pour moi bien plus que je ne sais parfois te le montrer.",
            "Je veux être ton refuge dans les jours difficiles, jamais une prison qui t’empêche d’être libre.",
            "Tu me manques dans les petites choses : nos conversations, ton rire et ces instants simples qui n’appartiennent qu’à nous.",
            "Je ne veux jamais cesser de te séduire, de te surprendre et de prendre soin de la tendresse entre nous.",
            "J’aime les moments que nous partageons, mais j’aime aussi la personne que tu es lorsque tu poursuis tes propres rêves.",
            "Si je devais recommencer, avec tout ce que je sais aujourd’hui, je voudrais encore avoir la chance de te rencontrer.",
            "Avec toi, je me sens chez moi, même au bout du monde.",
            "Tes mains dans les miennes, et tout devient simple.",
            "Je t’aime dans les grands moments comme dans les gestes les plus discrets.",
            "Merci de faire de nos jours ordinaires une histoire dont je suis fier(e).",
            "Je choisis encore ta main, ton rire et notre avenir."
        ),

        MsgCategory.RECONCILIATION_ENGAGEMENT to listOf(
            "Je sais que mes paroles ou mes actes ont pu te blesser. Je ne veux pas minimiser ta douleur : je veux t’écouter et comprendre.",
            "Mon orgueil ne doit pas être plus fort que mon amour. Je préfère faire un pas vers toi plutôt que laisser le silence nous éloigner.",
            "Je ne veux pas seulement te demander pardon ; je veux te montrer, par mes actes, que je peux apprendre de mes erreurs.",
            "Ne gardons pas nos frustrations enfermées. Parlons avec sincérité, même si la conversation est difficile.",
            "Je ne te demande pas d’oublier ce qui t’a fait mal. Je souhaite que nous puissions, à ton rythme, reconstruire la confiance.",
            "Je tiens à nous. Si tu en as encore envie, j’aimerais que nous cherchions ensemble une manière plus douce de nous comprendre.",
            "Je veux que nos efforts soient partagés. Une relation solide se construit à deux, avec de la présence et de la réciprocité.",
            "Je veux prendre soin de ton cœur autant que du mien, respecter tes limites et ne jamais considérer ton amour comme acquis.",
            "Construisons une relation qui nous ressemble : avec de la vérité, du respect, de la liberté et des projets communs.",
            "Je veux être ton partenaire dans les bons jours comme dans les périodes difficiles, sans te laisser porter seul(e) nos responsabilités.",
            "Respectons nos différences. Je n’ai pas besoin que tu sois comme moi pour continuer à apprendre à t’aimer.",
            "Je veux te soutenir dans tes projets et grandir à tes côtés, sans que l’un de nous ait à renoncer à ce qu’il est.",
            "Merci d'être l'homme qui me fait me sentir en sécurité.",
        ),

        MsgCategory.FOR_HIM to listOf(
            "Mon amour, tu es mon pilier et ma plus belle certitude. 💙",
            "Merci d'être l'homme qui me fait me sentir en sécurité.",
            "Ta force tranquille me rassure plus que tu ne l'imagines.",
            "Bonne journée, mon chéri. Que tout ce que tu entreprends te réussisse. 💪",
            "Tu mérites de grandes choses, et je crois en toi de tout mon cœur.",
            "Dans tes bras, tout me semble possible. 🤍",
            "Ta présence rend ma vie plus douce et plus lumineuse.",
            "Je t'admire pour ta persévérance et ta bonté.",
            "Tu es mon meilleur choix, aujourd'hui et pour toujours.",
            "Où que tu sois en ce moment, sache que mon cœur est avec toi.",
            "Merci pour ton soutien, tes sourires et ta patience.",
            "Mon roi, que cette journée te rapproche de tes rêves. 👑",
            "Je t'aime, simplement, profondément, sincèrement."
        ),
        MsgCategory.FOR_HER to listOf(
            "Ma chérie, tu es la plus belle chose qui me soit arrivée. 🌹",
            "Ton sourire est ma lumière préférée.",
            "Merci d'être la femme qui illumine mes jours.",
            "Tu es magnifique, au dehors comme au fond de ton cœur.",
            "Mon amour, je te souhaite une magnifique journée. N'oublie jamais que tu comptes énormément pour moi. ❤️",
            "Ta douceur calme mes tempêtes.",
            "Tu es forte, tu es précieuse, tu es aimée. 💖",
            "Ma reine, que cette journée soit aussi belle que toi. 👑",
            "Je t'aime plus que les mots ne peuvent le dire.",
            "Avec toi, chaque instant devient un souvenir précieux.",
            "Merci de croire en nous et de rendre notre histoire si belle.",
            "Bonne journée, mon amour. Que le bonheur te suive à chaque pas. 🌸",
            "Mon cœur bat plus fort quand je pense à toi. 💞"
        ),
        MsgCategory.FRIENDSHIP to listOf(
            "Un vrai ami est un cadeau rare. Merci d'être le mien. 🤝",
            "Avec toi, les bons moments sont meilleurs et les difficiles plus légers.",
            "Merci d'être là, dans les rires comme dans les larmes.",
            "Notre amitié est l'une de mes plus grandes richesses.",
            "Je pense à toi aujourd'hui et je te souhaite le meilleur.",
            "Les vrais amis ne se perdent pas, ils se retrouvent toujours.",
            "Tu fais partie des personnes qui rendent le monde meilleur.",
            "Merci pour ta loyauté, ton écoute et tes conseils.",
            "Peu importe la distance, tu restes tout près de mon cœur.",
            "Une journée sans un mot de toi, c'est un rayon de soleil en moins.",
            "Quelle chance j'ai de t'avoir dans ma vie !",
            "Courage, mon ami(e) : je suis là pour toi, quoi qu'il arrive.",
            "Que la vie te rende tout ce que tu offres aux autres. 🌟"
        ),
        MsgCategory.MOTIVATION to listOf(
            "Tu es capable de réaliser de grandes choses. 💪",
            "Même les petits pas te rapprochent de tes rêves.",
            "Chaque nouveau jour est une nouvelle chance de réussir.",
            "Ne renonce pas : le plus dur est souvent juste avant la réussite.",
            "Crois en toi, tu as plus de force que tu ne le penses.",
            "Le succès appartient à ceux qui persévèrent.",
            "Aujourd'hui, fais une chose dont ton futur toi te remerciera.",
            "Tes rêves méritent ton courage et ton énergie. ✨",
            "Tombe sept fois, relève-toi huit.",
            "La discipline d'aujourd'hui construit la liberté de demain.",
            "Tu n'as pas besoin d'être parfait pour commencer, seulement de commencer.",
            "Avance à ton rythme, mais avance.",
            "Ce que tu fais aujourd'hui prépare la personne que tu seras demain. 🚀"
        ),
        MsgCategory.CAREER to listOf(
            "Un travail bien fait aujourd'hui ouvre les portes de demain. 💼",
            "Ta compétence et ta persévérance feront la différence.",
            "Chaque défi professionnel est une occasion d'apprendre et de grandir.",
            "Honore ton parcours et vise toujours plus haut.",
            "Les grandes carrières se bâtissent un jour après l'autre.",
            "Bonne réunion, bon entretien, bonne présentation : tu es prêt(e) !",
            "Ose proposer tes idées : elles ont de la valeur.",
            "La réussite professionnelle commence par la confiance en soi.",
            "Apprends sans cesse, et les opportunités viendront à toi.",
            "Que cette semaine t'apporte des résultats à la hauteur de tes efforts.",
            "Un bon leader écoute, apprend et inspire. Tu l'es déjà.",
            "Tes efforts silencieux d'aujourd'hui feront du bruit demain.",
            "Félicitations pour ton travail acharné : le succès est en marche. 🏆"
        ),
        MsgCategory.COURAGE to listOf(
            "Après la tempête, le soleil revient toujours. 🌤️",
            "Tu es plus fort(e) que tes difficultés.",
            "Ce moment est difficile, mais il ne durera pas.",
            "Respire. Un pas après l'autre suffit.",
            "Tu n'es pas seul(e) : je suis là pour t'accompagner.",
            "Le courage, ce n'est pas l'absence de peur, c'est d'avancer malgré elle.",
            "Chaque épreuve surmontée fait de toi une personne plus solide.",
            "Tu as déjà traversé des moments difficiles, et tu es toujours debout.",
            "Permets-toi de te reposer, mais n'abandonne pas.",
            "Demain est une page blanche : tu peux y écrire une belle histoire.",
            "Je crois en ta force, même quand tu doutes de toi.",
            "Les larmes d'aujourd'hui arrosent les victoires de demain. 🌱",
            "Tiens bon : de belles choses arrivent à ceux qui ne lâchent pas."
        ),
        MsgCategory.GOOD_DAY to listOf(
            "Que cette journée t'apporte la paix, la joie et la réussite. ☀️",
            "Bonjour ! Que ce nouveau jour soit rempli de sourires et de belles surprises.",
            "Souris, respire et avance avec confiance.",
            "Je te souhaite une journée légère comme une plume et douce comme un rayon de soleil.",
            "Réveille-toi, le monde a besoin de ta lumière aujourd'hui.",
            "Bonne journée ! Que tout ce que tu touches se transforme en réussite.",
            "Aujourd'hui est un cadeau : profites-en pleinement. 🎁",
            "Que chaque instant de ta journée soit habité par la sérénité.",
            "Un café, un sourire, et cap sur une belle journée ! ☕",
            "Je t'envoie de l'énergie positive pour toute la journée.",
            "Que cette matinée soit le début d'une journée magnifique.",
            "Fais de cette journée une belle histoire à raconter.",
            "Bonne journée, et n'oublie pas que tu es une personne précieuse."
        ),
        MsgCategory.GOOD_NIGHT to listOf(
            "Bonne nuit. Que tes rêves soient doux et ton sommeil paisible. 🌙",
            "Repose-toi bien : demain t'attend avec de belles promesses.",
            "Ferme les yeux, respire, et laisse la nuit prendre soin de toi.",
            "Bonne nuit, que les étoiles veillent sur ton sommeil. ⭐",
            "Tu as fait de ton mieux aujourd'hui, et c'est déjà beaucoup.",
            "Que la douceur de cette nuit apaise ton cœur.",
            "Je pense à toi avant de m'endormir. Fais de beaux rêves. 💤",
            "Dépose tes soucis, la nuit s'en occupe.",
            "Douce nuit à toi, que l'aube t'apporte de la joie.",
            "Dors bien, mon cœur reste près du tien cette nuit.",
            "Demain est un nouveau départ : endors-toi en paix.",
            "Que le calme de la nuit te recharge d'énergie et de sérénité.",
            "Bonne nuit et à demain, avec le sourire. 😴"
        ),
        MsgCategory.BIRTHDAY to listOf(
            "Joyeux anniversaire ! Que cette nouvelle année soit remplie de bonheur. 🎂",
            "Un an de plus, c'est un an de sagesse, de souvenirs et de belles aventures.",
            "Que tous tes vœux se réalisent en ce jour spécial. 🎉",
            "Joyeux anniversaire à une personne qui rend le monde plus beau.",
            "Que la santé, la joie et la réussite t'accompagnent cette année.",
            "Aujourd'hui, c'est ton jour : savoure chaque instant !",
            "Je te souhaite une année pleine de rires, d'amour et de réussite.",
            "Merci d'exister : le monde est meilleur avec toi. 🎈",
            "Joyeux anniversaire ! Que cette journée soit aussi merveilleuse que toi.",
            "Que la vie te comble de bénédictions pour cette nouvelle année.",
            "Une nouvelle année commence : écris-la avec courage et enthousiasme.",
            "Bon anniversaire ! Que ton cœur déborde de bonheur aujourd'hui. 🥳",
            "Que cette année t'apporte tout ce que tu désires et plus encore. 🎁"
        ),
        MsgCategory.GRATITUDE to listOf(
            "Merci d'être là. Ta présence compte plus que tu ne le crois. 🙏",
            "Ma reconnaissance pour tout ce que tu fais est immense.",
            "Merci pour ta générosité, ton temps et ton soutien.",
            "Quel bonheur d'avoir croisé ton chemin.",
            "Un simple merci ne suffit pas, mais il vient du fond du cœur.",
            "Grâce à toi, j'ai appris, avancé et grandi.",
            "Merci d'avoir cru en moi quand j'en doutais.",
            "Ta bonté laisse des traces dans le cœur de ceux qui t'entourent.",
            "Chaque jour, je remercie la vie de t'avoir à mes côtés.",
            "Merci pour tout ce que tu es et pour tout ce que tu donnes. 💐",
            "La gratitude transforme ce que nous avons en abondance.",
            "Ton aide a fait toute la différence. Merci du fond du cœur.",
            "Merci d'être une lumière dans ma vie. ✨"
        ),
        MsgCategory.PEACE to listOf(
            "Que la paix habite ton cœur et ta maison aujourd'hui. 🕊️",
            "Le bonheur se cache souvent dans les petites choses simples.",
            "Respire profondément : l'instant présent est ton plus beau refuge.",
            "Je te souhaite la sérénité de l'âme et la joie de vivre.",
            "La vraie richesse, c'est un cœur en paix.",
            "Cultive la douceur : elle te rendra plus fort(e) que tu ne le crois.",
            "Que ta journée soit simple, paisible et pleine de lumière.",
            "Le bonheur grandit quand on le partage. 🌈",
            "Laisse partir ce que tu ne peux pas changer, accueille ce qui est beau.",
            "Un cœur calme voit mieux la beauté du monde.",
            "Que l'harmonie remplisse chacune de tes journées.",
            "Sois doux avec toi-même : tu fais de ton mieux. 🌿",
            "Le bonheur est un chemin que l'on dessine pas après pas."
        )
    )

    fun seed(): List<MessageEntity> =
        data.flatMap { (cat, list) -> list.map { MessageEntity(text = it, category = cat.name) } }
}
