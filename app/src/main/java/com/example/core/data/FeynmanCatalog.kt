package com.example.core.data

import com.example.core.localization.LText

data class ConceptualCheckpoint(
    val id: String,
    val label: LText,
    /** Each inner list is an OR-synonym group; ALL groups must match at least one token/stem. */
    val requiredConceptGroups: List<List<String>>
)

data class MisconceptionRule(
    val patternKeywords: List<String>,
    val warning: LText
)

data class FeynmanPrompt(
    val id: String,
    val topicId: String,
    val title: LText,
    val prompt: LText,
    val targetAudienceHint: LText,
    val checkpoints: List<ConceptualCheckpoint>,
    val misconceptionTriggers: List<MisconceptionRule> = emptyList(),
    val modelExplanation: LText,
    val relatedLessonId: String,
    val glossaryIds: List<String>,
    val linkedLab: LabRoute? = null
)

data class MisconceptionProbe(
    val id: String,
    val topicId: String,
    val claimTitle: LText,
    val statementClaim: LText,
    val options: List<LText>,
    val correctIndex: Int,
    val counterExample: LText,
    val coreCorrection: LText,
    val relatedLessonId: String,
    val linkedLab: LabRoute? = null
)

object FeynmanCatalog {

    val allPrompts: List<FeynmanPrompt> = listOf(
        FeynmanPrompt(
            id = "fy01",
            topicId = "gradient_descent",
            title = LText("Why Gradient Descent Uses Minus ∇L", "Perché la Discesa del Gradiente Usa il Segno Meno"),
            prompt = LText(
                "Explain in 2–3 clear sentences why Gradient Descent subtracts the gradient (w ← w - η∇L) instead of adding it, and what goes wrong if η is huge.",
                "Spiega in 2–3 frasi perché la Discesa del Gradiente sottrae il gradiente (w ← w - η∇L) e cosa succede se η è troppo grande."
            ),
            targetAudienceHint = LText("Mention: direction of ascent/uphill, minimizing/downhill, and step size overshooting.", "Cita: direzione di salita, discesa/minimo e passi troppo grandi."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_uphill",
                    LText("Gradient points uphill (direction of steepest increase)", "Il gradiente indica la direzione di massima salita"),
                    listOf(listOf("gradient", "slope", "gradiente", "pendenza"), listOf("uphill", "increas", "ascent", "steepest", "salita", "aument", "cresc"))
                ),
                ConceptualCheckpoint(
                    "cp_downhill",
                    LText("Subtracting moves opposite (downhill) to minimize loss", "Sottrarre sposta in discesa per ridurre la loss"),
                    listOf(listOf("subtract", "minus", "negative", "opposite", "sottra", "meno", "oppost"), listOf("downhill", "minimiz", "lower", "decreas", "discesa", "ridur", "minim"))
                ),
                ConceptualCheckpoint(
                    "cp_lr",
                    LText("Large learning rate η overshoots or diverges", "Un learning rate η enorme fa superare il minimo o divergere"),
                    listOf(listOf("learning rate", "eta", "step", "passo", "η"), listOf("overshoot", "diverg", "explod", "bounce", "jump", "supera", "esplod", "oscill"))
                )
            ),
            misconceptionTriggers = listOf(
                MisconceptionRule(
                    listOf("gradient points downhill", "points toward minimum", "punta in discesa", "punta al minimo"),
                    LText("Careful: the positive gradient ∇L points UPHILL (fastest increase), not downhill! That is why we negate it.", "Attenzione: il gradiente +∇L punta in SALITA, non in discesa; per questo lo sottraiamo.")
                )
            ),
            modelExplanation = LText(
                "The gradient ∇L points in the direction where loss increases fastest (uphill). Because we want to minimize loss, subtracting η∇L walks directly downhill toward a valley. If learning rate η is too large, updates overshoot across the minimum and can bounce wildly or diverge.",
                "Il gradiente ∇L indica la direzione di massima crescita (salita). Sottraendolo con w - η∇L si scende verso il minimo della loss; un η troppo alto fa saltare oltre la valle causando divergenza."
            ),
            relatedLessonId = "c2_gradient_descent",
            glossaryIds = listOf("gradient", "gradient_descent", "learning_rate"),
            linkedLab = LabRoute.CALCULUS
        ),
        FeynmanPrompt(
            id = "fy02",
            topicId = "dot_product",
            title = LText("Geometric Meaning of Dot Product & Cosine", "Significato Geometrico di Prodotto Scalare e Coseno"),
            prompt = LText(
                "In plain language, explain what the dot product u · v tells us geometrically about two vectors, and why cosine similarity divides by their lengths.",
                "Spiega in modo intuitivo cosa dice geometricamente u · v su due vettori e perché la cosine similarity divide per le loro lunghezze."
            ),
            targetAudienceHint = LText("Mention: alignment/angle, scaling by vector magnitudes, and comparing direction only.", "Cita: allineamento/angolo, lunghezza dei vettori e confronto solo sulla direzione."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_align",
                    LText("Measures alignment / projection / angle between vectors", "Misura allineamento, proiezione o angolo tra i vettori"),
                    listOf(listOf("align", "angle", "perpendicular", "orthogonal", "project", "direction", "angol", "direzion", "alline"))
                ),
                ConceptualCheckpoint(
                    "cp_mag",
                    LText("Raw dot product scales with vector lengths/magnitudes", "Il prodotto scalare dipende anche dalle lunghezze"),
                    listOf(listOf("length", "magnitude", "norm", "size", "scale", "lunghezz", "norma", "modul"))
                ),
                ConceptualCheckpoint(
                    "cp_norm",
                    LText("Dividing isolates angle/direction in [-1, 1]", "Dividere isola l'angolo puro tra -1 e 1"),
                    listOf(listOf("divid", "normaliz", "unit", "divid", "normalizz"), listOf("direction", "angle", "cos", "-1", "direzion", "angol"))
                )
            ),
            modelExplanation = LText(
                "The dot product u · v = ||u|| ||v|| cos(θ) combines how aligned two vectors point with how long both vectors are: positive means similar direction, zero means perpendicular. Dividing by ||u|| ||v|| removes length/magnitude differences so cosine similarity purely measures directional alignment between -1 and +1.",
                "Il prodotto scalare u · v combina allineamento direzionale e lunghezze dei vettori (0 se perpendicolari). Dividere per ||u|| ||v|| rimuove l'effetto della lunghezza per misurare solo l'angolo tra -1 e +1."
            ),
            relatedLessonId = "lad_cosine_sim",
            glossaryIds = listOf("dot_product", "orthogonal", "vector"),
            linkedLab = LabRoute.VECTORS
        ),
        FeynmanPrompt(
            id = "fy03",
            topicId = "matrix",
            title = LText("Why Matrix Multiplication Order Matters", "Perché l'Ordine tra Matrici Conta"),
            prompt = LText(
                "Explain why A · B is generally NOT equal to B · A—both in terms of transformations/shapes and concrete ML meaning.",
                "Spiega perché A · B di solito è diverso da B · A sia per forma/trasformazioni sia nel ML."
            ),
            targetAudienceHint = LText("Mention: sequential transformations don't commute, and inner dimensions may not even match.", "Cita: ordine delle trasformazioni e compatibilità delle dimensioni."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_shape",
                    LText("Inner shapes (m×n)(n×p) might fail or change output shape when reversed", "Le dimensioni interne possono risultare incompatibili invertendo l'ordine"),
                    listOf(listOf("shape", "dimension", "column", "row", "compatib", "dimension", "righ", "colonn"))
                ),
                ConceptualCheckpoint(
                    "cp_transform",
                    LText("Matrices compose transformations sequentially (order changes final geometry)", "Le matrici compongono trasformazioni in sequenza"),
                    listOf(listOf("transform", "rotat", "shear", "order", "sequen", "trasform", "ordin", "sequenz"))
                )
            ),
            modelExplanation = LText(
                "Multiplying B · A applies transformation A first and B second—just like putting on socks before shoes differs from shoes before socks (e.g., rotating then stretching differs from stretching then rotating). Moreover, shapes (m×n)(n×p) yield (m×p), whereas reversing (n×p)(m×n) is often invalid unless p == m.",
                "Le matrici applicano trasformazioni in sequenza (ruotare poi stirare dà un risultato diverso da stirare poi ruotare). Inoltre, se A è m×n e B è n×p, invertire B·A può persino essere dimensionalmente invalido."
            ),
            relatedLessonId = "lad_matmul_shapes",
            glossaryIds = listOf("matrix"),
            linkedLab = LabRoute.TRANSFORMS
        ),
        FeynmanPrompt(
            id = "fy04",
            topicId = "activation_function",
            title = LText("Why Neural Networks Need Nonlinear Activations", "Perché Servono Attivazioni Non Lineari"),
            prompt = LText(
                "If a neural network stacks 10 linear layers W₁₀...W₁x without ReLU/Sigmoid/Tanh in between, what happens to its expressive power?",
                "Se una rete impila 10 strati lineari senza ReLU/Sigmoide/Tanh, cosa succede alla sua capacità espressiva?"
            ),
            targetAudienceHint = LText("Mention: composition of linear maps collapses to a single matrix/line, cannot fit curves or XOR.", "Cita: la composizione collassa in un singolo strato lineare."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_collapse",
                    LText("Multiple linear layers collapse into one single linear transformation", "Più strati lineari collassano in una sola trasformazione lineare"),
                    listOf(listOf("single", "one", "collaps", "equival", "combin", "singol", "collass", "unic"), listOf("linear", "matrix", "line", "lineare", "matrice", "retta"))
                ),
                ConceptualCheckpoint(
                    "cp_nonlin",
                    LText("Activations bend space to learn nonlinear patterns like XOR", "Le attivazioni permettono di curvare i confini e risolvere problemi non lineari"),
                    listOf(listOf("nonlinear", "non-linear", "bend", "curv", "xor", "complex", "non lineare", "curv"))
                )
            ),
            misconceptionTriggers = listOf(
                MisconceptionRule(
                    listOf("depth still helps", "more parameters learn curves", "più strati bastano comunque"),
                    LText("No matter how many linear layers you add, W₂(W₁x) = (W₂W₁)x — algebraically identical to 1 flat layer!", "Anche con 100 strati lineari, W₂(W₁x) = (W₂W₁)x equivale sempre a 1 solo strato piatto.")
                )
            ),
            modelExplanation = LText(
                "A linear combination of linear layers is still just one linear transformation: W₂(W₁x) = (W₂W₁)x. Without nonlinear activations like ReLU or Sigmoid, a deep network cannot bend decision boundaries or solve nonlinear problems like XOR—no matter how many hidden layers you add.",
                "La composizione di strati lineari si riduce algebricamente a un'unica matrice (W₂W₁)x. Senza non-linearità come ReLU o Sigmoide, la rete resta equivalente a un modello lineare e non può apprendere curve o XOR."
            ),
            relatedLessonId = "nn1_neurons_activations",
            glossaryIds = listOf("activation_function", "relu", "sigmoid"),
            linkedLab = LabRoute.NEURAL_NET
        ),
        FeynmanPrompt(
            id = "fy05",
            topicId = "overfitting",
            title = LText("Why Scaling Must Never Peek at Test Data", "Perché lo Scaling Non Deve Vedere il Test Set"),
            prompt = LText(
                "Explain why computing mean/std across train + test BEFORE splitting is data leakage, even if you never look at test labels.",
                "Spiega perché calcolare media e deviazione standard su train + test PRIMA dello split è data leakage anche senza usare le label di test."
            ),
            targetAudienceHint = LText("Mention: distribution statistics leak into training, overly optimistic evaluation, unseen deployment mismatch.", "Cita: contaminazione statistica, stima ottimistica falsa."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_leak",
                    LText("Test feature distribution (mean/std) leaks into training preprocessing", "La distribuzione del test entra nel preprocessing del training"),
                    listOf(listOf("mean", "std", "stat", "distribut", "range", "media", "deviazion", "statist"), listOf("leak", "peek", "contamin", "train", "futur", "trapel", "contamin", "futur"))
                ),
                ConceptualCheckpoint(
                    "cp_fit_train",
                    LText("Must fit scaler on train split only, then transform test", "Lo scaler va addestrato solo sul train e poi applicato al test"),
                    listOf(listOf("only train", "train only", "training set", "fit on train", "solo train", "solo sul train"), listOf("transform", "apply", "test", "val", "applic", "test"))
                )
            ),
            modelExplanation = LText(
                "Even without touching labels, computing mean and std on combined train+test leaks knowledge about the future test distribution into the training pipeline. Validation metrics become artificially optimistic because real unseen data at inference cannot participate in scaling choices—you must always fit scalers strictly on X_train.",
                "Calcolare media e std sull'intero dataset introduce informazioni della distribuzione futura (test) nel training, falsando le metriche di validazione. Bisogna sempre fare fit solo su X_train e transform su test."
            ),
            relatedLessonId = "ml_feature_scaling",
            glossaryIds = listOf("overfitting", "feature"),
            linkedLab = LabRoute.FEATURE_ENG
        ),
        FeynmanPrompt(
            id = "fy06",
            topicId = "overfitting",
            title = LText("High Training Accuracy vs Poor Generalization", "Alta Accuratezza in Training vs Bassa Generalizzazione"),
            prompt = LText(
                "Your decision tree achieves 99.8% accuracy on training data but drops to 61% on validation. Explain what the model actually learned and two fixes.",
                "Un modello ottiene 99,8% sul train ma crolla al 61% in validazione. Spiega cosa ha appreso davvero e due rimedi."
            ),
            targetAudienceHint = LText("Mention: memorizing noise, variance, regularization/pruning/more data.", "Cita: memorizzazione del rumore, alta varianza e regolarizzazione/dati."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_mem",
                    LText("Model memorized random noise / quirks of training sample", "Il modello ha memorizzato il rumore invece del segnale generale"),
                    listOf(listOf("memoriz", "noise", "overfit", "rote", "memorizz", "rumor", "overfit"))
                ),
                ConceptualCheckpoint(
                    "cp_fix",
                    LText("Fixes: regularization / simplify depth / more data / dropout / cross-validation", "Rimedi: regolarizzazione, ridurre profondità, più dati"),
                    listOf(listOf("regulariz", "prun", "depth", "dropout", "simpl", "more data", "early stop", "regolarizz", "potat", "profond", "più dati"))
                )
            ),
            modelExplanation = LText(
                "The model overfitted: it used excessive complexity to memorize random noise and idiosyncrasies unique to the training sample rather than true underlying signal. Reducing model complexity (pruning max depth, adding L1/L2 regularization or dropout) or collecting more diverse data improves generalization.",
                "Il modello è in overfitting: ha memorizzato il rumore del training set invece della regola generale. Limitare la profondità, usare regolarizzazione L1/L2 o aggiungere dati migliora la generalizzazione."
            ),
            relatedLessonId = "mld_overfitting",
            glossaryIds = listOf("overfitting", "variance", "hyperparameter"),
            linkedLab = LabRoute.OVERFITTING_CURVE
        ),
        FeynmanPrompt(
            id = "fy07",
            topicId = "pca",
            title = LText("Why PCA Requires Mean-Centering First", "Perché la PCA Richiede Centratura alla Media"),
            prompt = LText(
                "Why must you subtract each feature's mean (X - mean) before finding Principal Components with SVD or covariance eigenvalues?",
                "Perché bisogna sottrarre la media di ogni colonna (X - mean) prima di trovare le componenti principali nella PCA?"
            ),
            targetAudienceHint = LText("Mention: variance measures spread around mean, otherwise first axis points toward origin offset.", "Cita: varianza rispetto alla media, altrimenti il primo asse punta all'offset dall'origine."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_center",
                    LText("Shifts data cloud to origin so variance is measured around the mean", "Sposta i dati all'origine così la varianza è misurata attorno alla media"),
                    listOf(listOf("center", "origin", "mean", "zero", "shift", "centr", "origin", "media"))
                ),
                ConceptualCheckpoint(
                    "cp_bias_pc1",
                    LText("Without centering, PC1 gets pulled toward the data's overall offset location", "Senza centrare, PC1 punta verso lo spostamento medio anziché la direzione di varianza"),
                    listOf(listOf("first", "pc1", "component", "axis", "offset", "spread", "variance", "primo", "component", "varianz", "asse"))
                )
            ),
            modelExplanation = LText(
                "PCA finds orthogonal directions through the origin maximizing variance around the cloud center. If features have large non-zero means, uncentered X^T X aligns the top eigenvector toward the vector from (0,0) to the cloud's centroid instead of capturing how points spread relative to one another.",
                "La PCA cerca assi passanti per l'origine lungo la massima varianza: se i dati non sono centrati sulla media, il primo autovettore punta semplicemente dalla (0,0) verso la media dei dati anziché lungo la dispersione interna."
            ),
            relatedLessonId = "adv_pca_rl_xai",
            glossaryIds = listOf("pca", "variance", "eigenvector"),
            linkedLab = LabRoute.PCA_DIM
        ),
        FeynmanPrompt(
            id = "fy08",
            topicId = "ml_metrics",
            title = LText("Why 99% Accuracy Misleads on Imbalanced Data", "Perché 99% di Accuratezza Inganna su Classi Sbilanciate"),
            prompt = LText(
                "In fraud detection where only 0.5% of transactions are fraud, a dumb model predicting 'Not Fraud' always scores 99.5% accuracy. Explain why and what metrics to check instead.",
                "Con 0,5% di frodi, un modello che predice sempre 'Non frode' ha 99,5% di accuracy. Spiega il problema e quali metriche usare."
            ),
            targetAudienceHint = LText("Mention: majority class dominates, zero recall on minority class, Precision/Recall/F1/PR-AUC.", "Cita: classe maggioritaria dominante, Recall=0 sui positivi, Precision/Recall/F1."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_maj",
                    LText("Majority class makes constant prediction score high while missing all minority positives", "La classe maggioritaria domina mentre i positivi vengono mancati tutti"),
                    listOf(listOf("majorit", "imbalanc", "miss", "zero", "all negative", "maggiorit", "sbilanci", "manc"))
                ),
                ConceptualCheckpoint(
                    "cp_pr",
                    LText("Use Precision, Recall, F1-Score, or PR-AUC / Confusion Matrix", "Usa Precision, Recall, F1, PR-AUC o Matrice di Confusione"),
                    listOf(listOf("precision", "recall", "f1", "pr-auc", "confusion", "matrice"))
                )
            ),
            modelExplanation = LText(
                "Accuracy weights every sample equally, so predicting 'negative' everywhere achieves 99.5% while achieving 0% Recall on actual fraud—catching zero fraudsters. On imbalanced classes, inspect the confusion matrix, Precision, Recall, F1-score, and Precision-Recall AUC.",
                "Su classi sbilanciate l'accuracy premia la classe maggioritaria anche quando la Recall sulle frodi è 0%. Occorre valutare Matrice di Confusione, Precision, Recall, F1 e PR-AUC."
            ),
            relatedLessonId = "ml_roc_pr_curves",
            glossaryIds = listOf("label"),
            linkedLab = LabRoute.DIAGNOSTICS
        ),
        FeynmanPrompt(
            id = "fy09",
            topicId = "transformers",
            title = LText("Why Attention Scales Logits by 1 / √d_k", "Perché l'Attention Divide per √d_k"),
            prompt = LText(
                "In Transformer self-attention scores (Q K^T) / √d_k, why do we divide by √d_k before Softmax?",
                "Nell'Attention (Q K^T) / √d_k, perché dividiamo per √d_k prima della Softmax?"
            ),
            targetAudienceHint = LText("Mention: dot product variance grows proportional to d_k, prevents Softmax saturation / vanishing gradients.", "Cita: la varianza del prodotto scalare cresce con d_k ed evita saturazione Softmax."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_var",
                    LText("Dot product variance scales with dimension d_k (std grows by √d_k)", "La varianza cresce proporzionalmente a d_k (deviazione standard √d_k)"),
                    listOf(listOf("varianc", "grow", "larg", "sum", "d_k", "dk", "varianz", "cresc", "grand"))
                ),
                ConceptualCheckpoint(
                    "cp_sat",
                    LText("Prevents extreme logits from saturating Softmax and killing gradients", "Evita che logit estremi saturino la Softmax azzerando i gradienti"),
                    listOf(listOf("softmax", "saturat", "vanish", "gradient", "peak", "satur", "gradient", "svanisc"))
                )
            ),
            modelExplanation = LText(
                "Summing d_k independent terms in Q·K makes variance grow proportional to d_k (standard deviation √d_k). Dividing by √d_k restores unit variance so logits do not push Softmax into tiny-gradient saturation zones when d_k is large.",
                "Sommando d_k componenti in Q·K la varianza cresce come d_k (deviazione standard √d_k). Dividere per √d_k riporta la varianza a 1 ed evita che Softmax saturi con gradienti quasi nulli."
            ),
            relatedLessonId = "tr_attention",
            glossaryIds = listOf("softmax", "dot_product", "variance"),
            linkedLab = LabRoute.TRANSFORMERS
        ),
        FeynmanPrompt(
            id = "fy10",
            topicId = "softmax",
            title = LText("Softmax + Cross-Entropy Synergy", "Sinergia Softmax + Cross-Entropy"),
            prompt = LText(
                "Explain intuitively what Cross-Entropy measures on Softmax probabilities and why its gradient (p - y) trains well.",
                "Spiega intuitivamente cosa misura la Cross-Entropy sulle probabilità Softmax e perché il gradiente (p - y) funziona così bene."
            ),
            targetAudienceHint = LText("Mention: penalizes confident wrong predictions strongly (-log p), gradient scales linearly with error (p - y).", "Cita: penalizza fortemente errori sicuri (-log p) e ha gradiente lineare (p - y)."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_log",
                    LText("Measures -log(p) of true class, harshly penalizing confident errors", "Misura -log(p) della classe vera penalizzando errori sicuri"),
                    listOf(listOf("log", "probab", "confiden", "penal", "true class", "logaritm", "probabil", "penalizz"))
                ),
                ConceptualCheckpoint(
                    "cp_grad",
                    LText("Gradient simplifies cleanly to (p - y), proportional to prediction error", "Il gradiente si semplifica in (p - y) proporzionale all'errore"),
                    listOf(listOf("p - y", "p-y", "error", "cancel", "linear", "errore", "cancella", "proporzional"))
                )
            ),
            modelExplanation = LText(
                "Cross-Entropy computes -log(p_true), giving tiny loss near 1.0 and exploding penalty when the model is confidently wrong. Combined with Softmax, derivatives cancel into ∂L/∂z = p - y: the step magnitude directly matches the probability error without sigmoid saturation.",
                "La Cross-Entropy applica -log(p_vera), punendo duramente previsioni sicure ma errate. Insieme a Softmax il gradiente si riduce a p - y, evitando il saturamento e scalando con l'errore."
            ),
            relatedLessonId = "ml_multiclass_softmax",
            glossaryIds = listOf("softmax", "loss_function", "gradient"),
            linkedLab = LabRoute.SOFTMAX_TEMP
        ),
        FeynmanPrompt(
            id = "fy11",
            topicId = "overfitting",
            title = LText("Bias–Variance Trade-Off Curve", "Compromesso Bias–Varianza"),
            prompt = LText(
                "Explain how increasing model complexity shifts Bias and Variance, and why test error traces a U-shaped curve.",
                "Spiega come l'aumento di complessità del modello cambia Bias e Varianza e perché l'errore di test forma una curva a U."
            ),
            targetAudienceHint = LText("Mention: simple models underfit (high bias), complex models overfit (high variance), test error hits an optimum in between.", "Cita: underfitting/bias alto vs overfitting/varianza alta e minimo intermedio."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_bias",
                    LText("Low complexity -> high bias (underfitting)", "Bassa complessità -> alto bias (underfitting)"),
                    listOf(listOf("bias", "underfit", "simple", "semplic", "sotto"))
                ),
                ConceptualCheckpoint(
                    "cp_var",
                    LText("High complexity -> high variance (overfitting)", "Alta complessità -> alta varianza (overfitting)"),
                    listOf(listOf("varianc", "overfit", "complex", "varianz", "compless"))
                ),
                ConceptualCheckpoint(
                    "cp_u",
                    LText("Total test error reaches sweet spot U-curve minimum", "L'errore totale di test trova un ottimo intermedio a U"),
                    listOf(listOf("u-curve", "u curve", "sweet", "middle", "trade", "minimum", "balanc", "compromess", "minim", "curva"))
                )
            ),
            modelExplanation = LText(
                "Too-simple models have high Bias (they underfit the true pattern systematically). As complexity grows, Bias drops while Variance rises because models become overly sensitive to finite sample noise—creating the U-shaped test error curve whose minimum balances both.",
                "Modelli troppo semplici hanno alto Bias (underfitting). Aumentando la complessità il Bias cala ma sale la Varianza (sensibilità al rumore del campione), producendo una curva a U dell'errore di test."
            ),
            relatedLessonId = "mld_regularization",
            glossaryIds = listOf("overfitting", "variance"),
            linkedLab = LabRoute.OVERFITTING_CURVE
        ),
        FeynmanPrompt(
            id = "fy12",
            topicId = "bayes_theorem",
            title = LText("Base Rates & Bayesian Updating", "Tassi Base e Aggiornamento Bayesiano"),
            prompt = LText(
                "Why can a 95%-accurate medical or anomaly test still have mostly false alarms when the condition is very rare?",
                "Perché un test accurato al 95% può produrre comunque molti falsi allarmi quando l'evento è molto raro?"
            ),
            targetAudienceHint = LText("Mention: prior probability / base rate is tiny, healthy population is huge so false positives outnumber true positives.", "Cita: prior/tasso base molto piccolo, popolazione sana enorme e falsi positivi numerosi."),
            checkpoints = listOf(
                ConceptualCheckpoint(
                    "cp_prior",
                    LText("Low prior / base rate means very few true cases exist", "Il prior / tasso base basso significa pochissimi veri positivi"),
                    listOf(listOf("prior", "base rate", "rare", "prevalen", "rar", "tasso base"))
                ),
                ConceptualCheckpoint(
                    "cp_fp",
                    LText("False positive rate on massive healthy majority creates many false alarms", "I falsi positivi sulla grande maggioranza sana superano i veri positivi"),
                    listOf(listOf("false positive", "false alarm", "majority", "healthy", "non-", "falsi positivi", "falsi allarmi", "maggioranza"))
                )
            ),
            modelExplanation = LText(
                "Because the healthy population is huge (low prior/base rate), even a small 5% false-positive rate generates far more false alarms in absolute count than true positives from the tiny rare group. Bayes' theorem weights likelihood by prior P(H) to prevent this base-rate fallacy.",
                "Con un evento raro (prior basso), la maggioranza sana è enorme: anche un 5% di falsi positivi produce in valore assoluto più allarmi falsi che veri positivi. Il teorema di Bayes integra il prior per evitare questo inganno."
            ),
            relatedLessonId = "s2_prob_bayes",
            glossaryIds = listOf("bayes_theorem", "naive_bayes"),
            linkedLab = LabRoute.BAYES_UPDATING
        )
    )

    val allMisconceptions: List<MisconceptionProbe> = listOf(
        MisconceptionProbe(
            id = "mc01",
            topicId = "correlation",
            claimTitle = LText("Correlation Implies Causation", "Correlazione Implica Causalità"),
            statementClaim = LText(
                "Claim: \"Ice cream sales and drowning incidents have correlation r = 0.89 — therefore ice cream causes drowning!\"",
                "Affermazione: \"Vendite di gelato e annegamenti hanno r = 0,89 — quindi il gelato causa annegamenti!\""
            ),
            options = listOf(
                LText("False — a confounding variable (summer heat) drives both!", "Falso — una variabile confondente (caldo estivo) guida entrambi!"),
                LText("True — any r > 0.8 proves direct causation", "Vero — ogni r > 0,8 dimostra causalità"),
                LText("True — if sample size N > 1000, r proves cause", "Vero — se N > 1000 la correlazione è causale")
            ),
            correctIndex = 0,
            counterExample = LText("Summer temperature increases BOTH swimming (drownings) and ice-cream buying, with zero causal link between ice cream and drowning.", "Il caldo estivo fa crescere sia i bagni al mare sia l'acquisto di gelati."),
            coreCorrection = LText("Correlation measures linear co-movement, never causal direction or confounders. Randomized controlled trials or causal graphs are needed for causation.", "La correlazione misura solo co-variazione lineare, mai causalità o variabili confondenti."),
            relatedLessonId = "csd_correlation",
            linkedLab = LabRoute.STATS
        ),
        MisconceptionProbe(
            id = "mc02",
            topicId = "ml_metrics",
            claimTitle = LText("High Accuracy Means Great Classifier", "Alta Accuracy Significa Ottimo Modello"),
            statementClaim = LText(
                "Claim: \"My rare-disease detector gets 99.2% test accuracy on 10,000 patients, so it's clinical-ready!\"",
                "Affermazione: \"Il mio detector di malattia rara ha 99,2% di accuracy su 10.000 pazienti, quindi è pronto!\""
            ),
            options = listOf(
                LText("False — if prevalence is 0.8%, predicting 'Healthy' always gets 99.2% with 0% Recall!", "Falso — con prevalenza 0,8%, predire sempre 'Sano' dà 99,2% e Recall 0%!"),
                LText("True — accuracy above 99% leaves minimal errors", "Vero — oltre il 99% gli errori sono trascurabili"),
                LText("False — only if MSE is > 0.5", "Falso — solo se MSE > 0,5")
            ),
            correctIndex = 0,
            counterExample = LText("If 9,920 patients are healthy and 80 are sick, a constant `predict(0)` scores 99.2% accuracy while missing 100% of sick patients!", "Su 80 malati e 9.920 sani, dire sempre 0 fa 99,2% mancando tutti gli 80 malati."),
            coreCorrection = LText("Never judge imbalanced problems by accuracy alone — always inspect Precision, Recall, F1, and PR-AUC.", "Mai giudicare classi sbilanciate dalla sola accuracy: controlla Precision, Recall, F1 e PR-AUC."),
            relatedLessonId = "ml_roc_pr_curves",
            linkedLab = LabRoute.DIAGNOSTICS
        ),
        MisconceptionProbe(
            id = "mc03",
            topicId = "activation_function",
            claimTitle = LText("Deep Linear Stacking Gains Expressivity", "Strati Lineari Profondi Apprendono Curve"),
            statementClaim = LText(
                "Claim: \"A 6-layer MLP without activation functions is faster and still learns nonlinear curves via depth.\"",
                "Affermazione: \"Un MLP a 6 strati senza attivazioni è più veloce e apprende comunque curve non lineari grazie alla profondità.\""
            ),
            options = listOf(
                LText("False — W₆...W₁x collapses into one single linear matrix W_eq·x", "Falso — W₆...W₁x collassa in una sola matrice lineare W_eq·x"),
                LText("True — multiplying 6 matrices creates degree-6 polynomials in x", "Vero — 6 matrici creano polinomi di grado 6 in x"),
                LText("True — biases supply curvature", "Vero — i bias introducono curvatura")
            ),
            correctIndex = 0,
            counterExample = LText("2(3x + 1) + 4 = 6x + 6: stacking linear functions still draws only flat straight lines/hyperplanes.", "2(3x + 1) + 4 = 6x + 6 resta sempre una retta."),
            coreCorrection = LText("Depth ONLY builds hierarchical nonlinear representations when nonlinear activations sit between linear layers.", "La profondità produce non-linearità solo grazie alle funzioni di attivazione tra gli strati."),
            relatedLessonId = "nn1_neurons_activations",
            linkedLab = LabRoute.NEURAL_NET
        ),
        MisconceptionProbe(
            id = "mc04",
            topicId = "overfitting",
            claimTitle = LText("Scaling Full Dataset Before Split Is Harmless", "Standardizzare Tutto il Dataset Prima dello Split È Innocuo"),
            statementClaim = LText(
                "Claim: \"Standardizing features on the whole CSV before `train_test_split` doesn't leak anything because no labels `y` are touched!\"",
                "Affermazione: \"Standardizzare le feature sull'intero CSV prima dello split non causa leakage perché non tocca `y`!\""
            ),
            options = listOf(
                LText("False — test mean and variance leak future distribution info into training", "Falso — media e varianza del test contaminano la trasformazione del training"),
                LText("True — X and y are separate so no leakage occurs", "Vero — X e y sono separati quindi nessun leakage"),
                LText("False — only if features aren't Gaussian", "Falso — solo se le feature non sono gaussiane")
            ),
            correctIndex = 0,
            counterExample = LText("If future test houses average €1M while training houses average €200k, pre-scaling lets train features encode knowledge of future test shift!", "La distribuzione futura entra nei parametri di scala del train."),
            coreCorrection = LText("Always split first, call `fit` ONLY on `X_train`, and apply `transform` to validation/test.", "Fai sempre lo split prima, poi `fit` SOLO su X_train e `transform` sul test."),
            relatedLessonId = "ml_feature_scaling",
            linkedLab = LabRoute.FEATURE_ENG
        ),
        MisconceptionProbe(
            id = "mc05",
            topicId = "overfitting",
            claimTitle = LText("More Features Always Improve Performance", "Più Feature Migliorano Sempre il Modello"),
            statementClaim = LText(
                "Claim: \"Adding 500 random/weak polynomial features guarantees lower error because the model has richer information.\"",
                "Affermazione: \"Aggiungere 500 feature extra garantisce errore più basso perché il modello ha più informazione.\""
            ),
            options = listOf(
                LText("False — noisy dimensions inflate variance and worsen test error without regularization", "Falso — dimensioni rumorose aumentano la varianza peggiorando l'errore di test"),
                LText("True — extra features only decrease error", "Vero — feature in più possono solo ridurre l'errore"),
                LText("True — unless dataset is balanced", "Vero — tranne se il dataset è bilanciato")
            ),
            correctIndex = 0,
            counterExample = LText("Fitting a degree-15 polynomial to 16 noisy points drops train error to ~0 while validation error spikes wildly!", "Un polinomio di grado 15 su 16 punti rumorosi fa crollare l'errore di train e esplodere il test!"),
            coreCorrection = LText("Training error tends to shrink with more features, but test error worsens when extra degrees of freedom overfit finite samples.", "Più feature possono ridurre l'errore in training ma spesso peggiorano il test (varianza / curse of dimensionality)."),
            relatedLessonId = "ml_poly_features",
            linkedLab = LabRoute.OVERFITTING_CURVE
        ),
        MisconceptionProbe(
            id = "mc06",
            topicId = "feature_scaling",
            claimTitle = LText("Large Variance Means High Importance", "Varianza Grande Significa Feature Più Importante"),
            statementClaim = LText(
                "Claim: \"Feature A (meters, std = 2.0) has smaller variance than Feature B (centimeters, std = 200.0), so Feature B is 100× more important!\"",
                "Affermazione: \"Feature A (metri, std = 2) ha varianza minore di Feature B (cm, std = 200), quindi B è 100× più importante!\""
            ),
            options = listOf(
                LText("False — raw variance depends on measurement units; scaling units flips PCA/KNN!", "Falso — la varianza grezza dipende dall'unità di misura!"),
                LText("True — variance directly reflects predictive signal", "Vero — la varianza riflette direttamente il segnale predittivo"),
                LText("True — linear regression ignores feature scale", "Vero — ma solo KNN se ne cura")
            ),
            correctIndex = 0,
            counterExample = LText("Converting height from meters to millimeters multiplies its variance by 1,000,000 without adding a drop of real information!", "Convertire da metri a millimetri moltiplica la varianza per 1.000.000 senza aggiungere informazione."),
            coreCorrection = LText("Standardize features to common scale before distance-based (KNN/K-Means), regularized (Ridge/Lasso), and PCA algorithms.", "Standardizza le feature prima di algoritmi basati su distanza, regolarizzazione o PCA."),
            relatedLessonId = "ml_feature_scaling",
            linkedLab = LabRoute.FEATURE_ENG
        ),
        MisconceptionProbe(
            id = "mc07",
            topicId = "pca",
            claimTitle = LText("PCA Without Centering Is Still Valid", "PCA Senza Centratura Resta Valida"),
            statementClaim = LText(
                "Claim: \"Running eigendecomposition on raw `X.T @ X` gives the exact same principal directions as centered PCA.\"",
                "Affermazione: \"Eseguire autovalori su `X.T @ X` non centrato dà esattamente gli stessi assi della PCA.\""
            ),
            options = listOf(
                LText("False — uncentered X.T @ X pulls PC1 toward the data mean instead of spread around the cloud!", "Falso — senza centrare, PC1 punta verso la media invece che lungo la varianza!"),
                LText("True — shifting all points adds 0 to eigenvectors", "Vero — traslare i dati non cambia gli autovettori"),
                LText("True — covariance equals X.T @ X / N regardless of mean", "Vero — la covarianza coincide sempre con X.T @ X / N")
            ),
            correctIndex = 0,
            counterExample = LText("Take points `[100, 100]` and `[101, 99]` spreading along `[1, -1]`. Uncentered PC1 points near `[1, 1]` toward `(100, 100)`!", "Per punti intorno a `(100,100)` con dispersione ortogonale, senza centrare PC1 punta a `(1,1)`!"),
            coreCorrection = LText("Always center features (`X - X.mean(axis=0)`) before covariance / SVD PCA.", "Centra sempre `X - mean` prima di covarianza o SVD."),
            relatedLessonId = "adv_pca_rl_xai",
            linkedLab = LabRoute.PCA_DIM
        ),
        MisconceptionProbe(
            id = "mc08",
            topicId = "gradient_descent",
            claimTitle = LText("Gradient = 0 Always Means Global Minimum", "Gradiente = 0 Garantisce il Minimo Globale"),
            statementClaim = LText(
                "Claim: \"In deep neural networks, whenever ∇L = 0, training has reached the unique global minimum.\"",
                "Affermazione: \"Nelle reti neurali, quando ∇L = 0 si è raggiunto l'unico minimo globale.\""
            ),
            options = listOf(
                LText("False — ∇L = 0 also occurs at saddle points and non-global local minima/plateaus!", "Falso — ∇L = 0 accade anche in punti di sella e minimi locali!"),
                LText("True — loss surfaces in ML are always strictly convex", "Vero — ogni loss nel ML è sempre strettamente convessa"),
                LText("False — ∇L = 0 actually means a maximum only", "Falso — indica solo massimi")
            ),
            correctIndex = 0,
            counterExample = LText("For f(x, y) = x² - y², at (0, 0) the gradient is [0, 0] yet it curves downward along y (saddle point).", "In f(x,y) = x² - y², l'origine ha gradiente nullo ma è una sella!"),
            coreCorrection = LText("Deep neural nets are non-convex; stochastic noise (SGD/Adam) helps escape flat plateaus and saddle points.", "Le reti profonde non sono convesse: punti di sella e minimi locali hanno tutti ∇L = 0."),
            relatedLessonId = "c9_convexity",
            linkedLab = LabRoute.PARTIALS_CONTOUR
        ),
        MisconceptionProbe(
            id = "mc09",
            topicId = "bayes_theorem",
            claimTitle = LText("P(Hypothesis | Data) Equals P(Data | Hypothesis)", "P(Ipotesi | Dati) Uguale a P(Dati | Ipotesi)"),
            statementClaim = LText(
                "Claim: \"If 95% of spam emails contain the word 'WINNER', then any email containing 'WINNER' has a 95% chance of being spam.\"",
                "Affermazione: \"Se il 95% dello spam contiene 'VINCI', allora un'email con 'VINCI' è spam al 95%.\""
            ),
            options = listOf(
                LText("False — ignores how common the word is in legitimate emails and overall spam prior!", "Falso — ignora quanto spesso la parola appare nelle email normali e il prior dello spam!"),
                LText("True — conditional probabilities are symmetric", "Vero — le probabilità condizionate sono simmetriche"),
                LText("True — 95% sensitivity implies 95% precision", "Vero — 95% sensibilità implica 95% precision")
            ),
            correctIndex = 0,
            counterExample = LText("99% of humans have two legs, so `P(2 legs | billionaire) ≈ 0.99`, yet `P(billionaire | 2 legs)` is tiny!", "Il 99% dei miliardari ha due gambe, ma avere due gambe non rende miliardario al 99%!"),
            coreCorrection = LText("Never swap P(E|H) and P(H|E): apply Bayes' Theorem using priors and false-positive rate.", "Non scambiare P(E|H) con P(H|E): usa sempre Bayes."),
            relatedLessonId = "s2_prob_bayes",
            linkedLab = LabRoute.BAYES_UPDATING
        ),
        MisconceptionProbe(
            id = "mc10",
            topicId = "knn",
            claimTitle = LText("Larger K Makes KNN More Complex / Overfit", "K Grande Rende KNN Più Complesso / Overfitting"),
            statementClaim = LText(
                "Claim: \"Increasing K from 1 to 25 in KNN makes the decision boundary jagged and more prone to overfitting.\"",
                "Affermazione: \"Aumentare K da 1 a 25 in KNN rende il confine più frastagliato e soggetto a overfitting.\""
            ),
            options = listOf(
                LText("False — K=1 overfits noisy neighbors; larger K averages more neighbors -> smoother boundary!", "Falso — è K=1 a fare overfitting; K grande media più vicini rendendo il confine più liscio!"),
                LText("True — more neighbors increases parameter count", "Vero — più vicini aumentano i parametri"),
                LText("True — K=25 memorizes every training point", "Vero — K=25 memorizza ogni punto")
            ),
            correctIndex = 0,
            counterExample = LText("With K=N (all samples), KNN predicts the constant global majority class everywhere — maximal underfitting, not overfitting!", "Con K = N tutto lo spazio ottiene la stessa classe maggioritaria (massimo underfitting)."),
            coreCorrection = LText("In KNN, complexity moves INVERSELY with K: small K = high variance (overfit), large K = high bias (underfit).", "In KNN la complessità cala al crescere di K."),
            relatedLessonId = "ml_knn_deep",
            linkedLab = LabRoute.ML_CLASSIFY
        ),
        MisconceptionProbe(
            id = "mc11",
            topicId = "regularization",
            claimTitle = LText("L2 Ridge Forces Weights to Exact Zero", "L2 Ridge Azzera Esattamente i Pesi"),
            statementClaim = LText(
                "Claim: \"L2 (Ridge) weight decay zeroes out irrelevant feature weights cleanly to 0.0, just like L1 (Lasso).\"",
                "Affermazione: \"La regolarizzazione L2 (Ridge) azzera esattamente a 0,0 i pesi inutili come L1 (Lasso).\""
            ),
            options = listOf(
                LText("False — Ridge shrinks weights toward 0 smoothly without exact sparsity; Lasso L1 creates exact 0s!", "Falso — L2 riduce i pesi verso 0 senza azzerarli esattamente; è L1 (Lasso) a dare sparsità!"),
                LText("True — quadratic penalty stops at 0 with sharp corners", "Vero — la penalità quadratica ha spigoli sugli assi"),
                LText("False — Ridge only increases weights", "Falso — Ridge aumenta i pesi")
            ),
            correctIndex = 0,
            counterExample = LText("Derivative of λw² is 2λw, which vanishes near 0 so tiny weights shrink slowly instead of snapping onto axes like Lasso's constant ±λ slope.", "La derivata di w² tende a 0 vicino all'origine mentre |w| mantiene spinta costante ±λ."),
            coreCorrection = LText("L1 diamond corners encourage exact zeros (feature selection); L2 circle penalty distributes small balanced weights across correlated features.", "L1 produce sparsità esatta; L2 riduce i pesi in modo uniforme."),
            relatedLessonId = "mld_regularization",
            linkedLab = LabRoute.REGULARIZATION
        ),
        MisconceptionProbe(
            id = "mc12",
            topicId = "neural_nets",
            claimTitle = LText("Relu(z) Is Zero Everywhere So It Cannot Learn", "ReLU(z) Azzera Tutti i Gradienti"),
            statementClaim = LText(
                "Claim: \"Because ReLU is flat (derivative 0) for negatives, ReLU kills gradients on EVERY neuron during backpropagation.\"",
                "Affermazione: \"Poiché ReLU ha derivata 0 per negativi, azzera i gradienti di OGNI neurone.\""
            ),
            options = listOf(
                LText("False — for z > 0, ReLU has derivative 1.0 (no shrinking!); only neurons stuck with z ≤ 0 for ALL samples die.", "Falso — per z > 0 la derivata è esattamente 1,0! Muoiono solo i neuroni con z ≤ 0 su tutti i dati."),
                LText("True — piecewise linear means zero derivative everywhere", "Vero — lineare a tratti significa derivata zero"),
                LText("True — ReLU vanishes faster than Sigmoid at z = +5", "Vero — ReLU svanisce più della Sigmoide per z = +5")
            ),
            correctIndex = 0,
            counterExample = LText("At z = +5, σ'(5) ≈ 0.0066 (near zero), whereas ReLU'(5) = 1.000 — preserving full gradient flow!", "Per z = +5, σ'(5) ≈ 0,0066 mentre ReLU'(5) = 1,0!"),
            coreCorrection = LText("ReLU solves positive-side vanishing gradients cleanly; Dead ReLU only happens when weights/bias shift all sample activations negative.", "ReLU evita il vanishing sul lato positivo; il Dead ReLU accade solo se z ≤ 0 su tutto il batch."),
            relatedLessonId = "nn2_backprop",
            linkedLab = LabRoute.AUTOGRAD_GRAPH
        ),
        MisconceptionProbe(
            id = "mc13",
            topicId = "transformers",
            claimTitle = LText("Transformers Process Tokens Sequentially Like RNNs", "I Transformer Elaborano Token in Sequenza Come RNN"),
            statementClaim = LText(
                "Claim: \"Without recurrence, self-attention reads tokens one-by-one sequentially and cannot distinguish word order without looping.\"",
                "Affermazione: \"La self-attention legge i token uno per volta e ignora sempre l'ordine anche con codifica posizionale.\""
            ),
            options = listOf(
                LText("False — attention computes all pairs in parallel via matrix multiply and injects order via Positional Encoding!", "Falso — l'attention elabora tutti i token in parallelo e usa Positional Encoding per l'ordine!"),
                LText("True — attention uses hidden state loops internally", "Vero — usa cicli nascosti interni"),
                LText("True — positional encodings erase semantic meaning", "Vero — le posizioni cancellano la semantica")
            ),
            correctIndex = 0,
            counterExample = LText("Adding sinusoidal or RoPE positional vectors breaks permutation symmetry while keeping matrix ops Q K^T parallel across sequence length T!", "Le codifiche posizionali rompono la simmetria mantenendo il calcolo Q K^T parallelo."),
            coreCorrection = LText("Self-attention is permutation-equivariant natively, so Transformers add Positional Encodings rather than sequential loops.", "La self-attention è parallela e ottiene l'ordine tramite Positional Encoding."),
            relatedLessonId = "tr_tokens_emb",
            linkedLab = LabRoute.POS_ENCODING
        ),
        MisconceptionProbe(
            id = "mc14",
            topicId = "statistics",
            claimTitle = LText("p-value = 0.04 Means 96% Probability H₁ Is True", "p-value = 0,04 Significa 96% Che H₁ Sia Vera"),
            statementClaim = LText(
                "Claim: \"We got p = 0.04, which proves there is a 96% probability our alternative hypothesis H₁ is true!\"",
                "Affermazione: \"Abbiamo ottenuto p = 0,04, quindi c'è il 96% di probabilità che l'ipotesi alternativa H₁ sia vera!\""
            ),
            options = listOf(
                LText("False — p is P(data as extreme | H₀ true), NOT P(H₀ true | data)!", "Falso — p è P(dati così estremi | H₀ vera), NON P(H₀ vera | dati)!"),
                LText("True — 1 - p always equals posterior probability of H₁", "Vero — 1 - p è sempre la probabilità di H₁"),
                LText("False — p must be < 0.50 to compute posterior", "Falso — serve p < 0,50")
            ),
            correctIndex = 0,
            counterExample = LText("If you test 100 completely impossible random hypotheses at α = 0.05, ~5 false positives will still yield p < 0.05!", "Testando 100 ipotesi casuali con α = 0,05, circa 5 daranno comunque p < 0,05!"),
            coreCorrection = LText("A p-value assumes H₀ is true and asks how surprising the sample statistic is; it is never P(H₀ | data) without priors (Bayes).", "Il p-value assume H₀ vera e misura la rarità dei dati, mai la probabilità dell'ipotesi."),
            relatedLessonId = "s2_prob_bayes",
            linkedLab = LabRoute.HYPOTHESIS_TEST
        )
    )
}
