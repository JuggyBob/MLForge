package com.example.core.data

import com.example.core.localization.LText

val extraLinearAlgebraLessons: List<Lesson> = listOf(
    Lesson(
        id = "lad_vector_spaces",
        moduleId = "mod_la_deep",
        chapter = LText("Spaces & Structure", "Spazi e Strutture"),
        title = LText("Vector Spaces & Subspaces", "Spazi e Sottospazi Vettoriali"),
        summary = LText(
            "What makes a valid space where adding and scaling never leaves the room — subspaces containing the origin.",
            "Cosa rende valido uno spazio chiuso rispetto a somma e scala — i sottospazi che passano per l'origine."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("la1_vectors"),
        objectives = listOf(
            LText("Check closure under vector addition and scalar multiplication.", "Verificare chiusura per somma e moltiplicazione scalare."),
            LText("See why every valid subspace passes through zero.", "Capire perché ogni sottospazio contiene sempre l'origine.")
        ),
        intuition = LText(
            "A vector space ℝⁿ is just a playground where you can freely add arrows and stretch them without ever leaving the playground. A subspace is a flat slice — like a line through (0, 0) or a plane through (0, 0, 0) — that stays closed inside itself.",
            "Uno spazio vettoriale ℝⁿ permette di sommare e scalare vettori restando dentro lo spazio. Un sottospazio è una fetta piatta che passa sempre per l'origine (0, 0)."
        ),
        analogy = LText(
            "A flat wooden floor passing through sea level (0, 0, 0): walk in any direction on the floor or scale your steps, and you stay on the floor. Lift it off the origin and scaling by 0 leaves it!",
            "Un pavimento che passa per il punto (0, 0, 0): moltiplicando per 0 resti sul pavimento."
        ),
        formula = "c\\mathbf{u} + d\\mathbf{v} \\in V \\quad \\forall\\, c,d \\in \\mathbb{R},\\; \\mathbf{u},\\mathbf{v} \\in V",
        symbols = listOf(
            SymbolMeaning("V", LText("Vector space / subspace.", "Spazio / sottospazio vettoriale.")),
            SymbolMeaning("\\mathbf{0}", LText("Zero vector — must always belong to V.", "Vettore nullo — deve appartenere a V."))
        ),
        workedExampleTitle = LText("Is the line y = 2x a subspace vs y = 2x + 1?", "y = 2x è un sottospazio rispetto a y = 2x + 1?"),
        workedSteps = listOf(
            WorkedStep("For y = 2x: (1, 2) + (2, 4) = (3, 6)  → 6 = 2(3) ✓", LText("Passes through (0, 0) and is closed under addition/scaling!", "Passa per (0, 0) ed è chiuso per somma e scala!")),
            WorkedStep("For y = 2x + 1: 0 · (0, 1) = (0, 0), not on line ✗", LText("Does not contain zero — it's an affine line, not a subspace.", "Non contiene lo zero: non è un sottospazio."))
        ),
        mlConnection = LText(
            "Word embeddings, latent spaces in VAEs, and low-rank LoRA adapters live inside learned vector subspaces.",
            "Embedding di parole, spazi latenti e adattatori LoRA vivono in sottospazi vettoriali."
        ),
        commonMistake = LText(
            "Thinking any flat line or plane is a subspace — if it misses (0, 0), multiplying by 0 kicks you out!",
            "Pensare che ogni retta sia un sottospazio: se non passa per (0, 0), moltiplicare per 0 esce dalla retta!"
        ),
        keyTakeaways = listOf(
            LText("Subspaces contain 0 and are closed under linear combinations.", "I sottospazi contengono 0 e sono chiusi alle combinazioni lineari.")
        ),
        linkedLab = LabRoute.VECTORS
    ),
    Lesson(
        id = "lad_span_basis",
        moduleId = "mod_la_deep",
        chapter = LText("Spaces & Structure", "Spazi e Strutture"),
        title = LText("Linear Combinations, Span & Basis", "Combinazioni Lineari, Span e Base"),
        summary = LText(
            "Every coordinate vector [x, y] is simply x·î + y·ĵ — discover how basis vectors build spaces.",
            "Ogni vettore [x, y] è semplicemente x·î + y·ĵ — scopri come una base costruisce lo spazio."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 9,
        prerequisites = listOf("lad_vector_spaces"),
        objectives = listOf(
            LText("Build vectors from linear combinations c₁v₁ + c₂v₂.", "Costruire vettori come combinazioni lineari c₁v₁ + c₂v₂."),
            LText("Recognize when two 2D vectors span all of ℝ².", "Capire quando due vettori generano tutto ℝ².")
        ),
        intuition = LText(
            "Suppose you can take steps only along two compass arrows v₁ and v₂. All possible destinations you can reach by combining c₁v₁ + c₂v₂ form their Span. If those two arrows point in non-parallel directions, they form a Basis for the whole 2D plane!",
            "Se puoi muoverti solo lungo v₁ e v₂, tutti i punti raggiungibili con c₁v₁ + c₂v₂ formano il loro Span. Se non sono paralleli, sono una Base di tutto il piano."
        ),
        analogy = LText(
            "Standard RGB screen colors (Red, Green, Blue) are basis vectors: adjusting three sliders spans millions of colors!",
            "Rosso, Verde e Blu sono i vettori di base di uno schermo: tre slider generano milioni di colori!"
        ),
        formula = "\\mathbf{w} = c_1 \\mathbf{v}_1 + c_2 \\mathbf{v}_2, \\qquad \\text{Span}(\\{\\mathbf{v}_1, \\mathbf{v}_2\\})",
        symbols = listOf(
            SymbolMeaning("c₁, c₂", LText("Scalar weights scaling each basis vector.", "Pesi scalari della combinazione lineare."))
        ),
        workedExampleTitle = LText("Express [5, 7] in standard basis and custom basis", "Esprimi [5, 7] nella base standard e in un'altra base"),
        workedSteps = listOf(
            WorkedStep("[5, 7] = 5·[1, 0] + 7·[0, 1]", LText("Standard basis weights are just the coordinates themselves.", "Nella base standard i pesi sono le coordinate stesse.")),
            WorkedStep("With u=[1,1], v=[1,-1]: 6·[1,1] + (-1)·[1,-1] = [5, 7]", LText("Different non-parallel pairs still reach every 2D point!", "Qualsiasi coppia non parallela raggiunge ogni punto 2D!"))
        ),
        mlConnection = LText(
            "PCA picks an optimal orthogonal basis rotated along your dataset's richest information directions.",
            "La PCA sceglie una base ortogonale ottimale allineata alle direzioni più informative dei dati."
        ),
        commonMistake = LText(
            "Assuming [1, 2] and [2, 4] span 2D space — they lie on the exact same line so their span is only 1D!",
            "Credere che [1, 2] e [2, 4] generino il piano 2D: essendo paralleli generano solo una retta 1D!"
        ),
        keyTakeaways = listOf(
            LText("A basis is a minimal set of vectors that spans the entire space.", "Una base è un insieme minimo che genera tutto lo spazio.")
        ),
        linkedLab = LabRoute.TRANSFORMS
    ),
    Lesson(
        id = "lad_lin_indep",
        moduleId = "mod_la_deep",
        chapter = LText("Spaces & Structure", "Spazi e Strutture"),
        title = LText("Linear Independence & Dimension", "Indipendenza Lineare e Dimensione"),
        summary = LText(
            "Detect redundant features that are hidden combinations of other columns (multicollinearity).",
            "Individua feature ridondanti che sono combinazioni nascoste di altre colonne."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("lad_span_basis"),
        objectives = listOf(
            LText("Distinguish linearly independent vectors from redundant ones.", "Distinguere vettori linearmente indipendenti da quelli dipendenti."),
            LText("Explain dimension as the count of independent basis directions.", "Definire la dimensione come numero di direzioni indipendenti.")
        ),
        intuition = LText(
            "A team of vectors is linearly independent if NO member can be built out of the others. If column 3 equals (column 1 + column 2), column 3 adds zero genuinely new geometric dimension — it is redundant!",
            "Un insieme di vettori è linearmente indipendente se NESSUNO può essere costruito dagli altri. Se una colonna è somma delle altre, non aggiunge nessuna nuova dimensione!"
        ),
        analogy = LText(
            "Including 'price in euros', 'price in dollars', and 'price in cents' as three ML columns gives only 1 true dimension of information!",
            "Inserire 'prezzo in euro', 'in dollari' e 'in centesimi' in un modello fornisce comunque 1 sola dimensione reale di informazione!"
        ),
        formula = "c_1\\mathbf{v}_1 + c_2\\mathbf{v}_2 + \\dots + c_k\\mathbf{v}_k = \\mathbf{0} \\implies c_1 = c_2 = \\dots = c_k = 0",
        symbols = listOf(
            SymbolMeaning("dim(V)", LText("Exact number of independent basis vectors in V.", "Numero esatto di vettori indipendenti nella base."))
        ),
        workedExampleTitle = LText("Test [1, 2], [3, 6]", "Verifica [1, 2], [3, 6]"),
        workedSteps = listOf(
            WorkedStep("3·[1, 2] - 1·[3, 6] = [0, 0]", LText("Non-zero coefficients yield zero → linearly DEPENDENT!", "Coefficienti non nulli danno zero → DIPENDENTI!"))
        ),
        mlConnection = LText(
            "Collinear features make linear regression's XᵀX matrix singular or unstable (multicollinearity) unless regularized with Ridge (L2) or pruned.",
            "Feature collineari rendono XᵀX singolare nella regressione lineare se non si usa regolarizzazione Ridge."
        ),
        commonMistake = LText(
            "Thinking 4 vectors in 3D space can be linearly independent. In nD space, at most n vectors can ever be independent!",
            "Credere che 4 vettori in 3D possano essere indipendenti: in ℝⁿ al massimo n vettori sono indipendenti!"
        ),
        keyTakeaways = listOf(
            LText("Independent vectors bring genuinely new directions.", "Vettori indipendenti portano direzioni davvero nuove.")
        ),
        linkedLab = LabRoute.VECTORS,
        check = KnowledgeCheck(
            question = LText("Are v₁ = [1, 0, 2] and v₂ = [2, 0, 4] linearly independent?", "I vettori v₁ = [1, 0, 2] e v₂ = [2, 0, 4] sono linearmente indipendenti?"),
            options = listOf(LText("No, v₂ = 2·v₁ (dependent)", "No, v₂ = 2·v₁ (dipendenti)"), LText("Yes, independent", "Sì, indipendenti")),
            correctIndex = 0,
            hint = LText("Check if one vector is just a scaled copy of the other.", "Controlla se uno è multiplo dell'altro."),
            explanation = LText("v₂ is exactly twice v₁, so they sit along the same 1D line.", "v₂ è esattamente il doppio di v₁.")
        )
    ),
    Lesson(
        id = "lad_matrix_vector",
        moduleId = "mod_la_deep",
        chapter = LText("Linear Systems", "Sistemi Lineari"),
        title = LText("Matrix–Vector Multiplication Views", "Viste sul Prodotto Matrice–Vettore"),
        summary = LText(
            "See Ax simultaneously as row dot products AND as a weighted blend of A's columns.",
            "Vedi Ax sia come prodotti scalari per riga sia come combinazione pesata delle colonne di A."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("lad_matmul_rowcol", "lad_span_basis"),
        objectives = listOf(
            LText("Compute Ax using column linear combinations.", "Calcolare Ax come combinazione lineare delle colonne."),
            LText("Connect column view directly to where unit basis vectors land.", "Collegare la vista per colonne alla trasformazione della base.")
        ),
        intuition = LText(
            "There are two complementary ways to compute A·x. Row view: dot each row of A with x. Column view (even deeper!): A·x literally combines A's columns weighted by the numbers inside x! Column 1 of A is always where [1, 0] lands.",
            "Due modi di vedere A·x: per righe (prodotti scalari) e per colonne (somma pesata delle colonne di A con i pesi in x!). La prima colonna di A è dove atterra [1, 0]."
        ),
        analogy = LText(
            "x = [3, 2] means 'take 3 parts of column 1 plus 2 parts of column 2.'",
            "x = [3, 2] significa 'prendi 3 volte la colonna 1 più 2 volte la colonna 2'."
        ),
        formula = "A\\mathbf{x} = x_1\\mathbf{a}_1 + x_2\\mathbf{a}_2 + \\dots + x_n\\mathbf{a}_n",
        symbols = listOf(
            SymbolMeaning("\\mathbf{a}_j", LText("j-th column vector of matrix A.", "j-esima colonna della matrice A."))
        ),
        workedExampleTitle = LText("Column view of [[1, 3], [2, -1]] · [2, 1]", "Vista per colonne di [[1, 3], [2, -1]] · [2, 1]"),
        workedSteps = listOf(
            WorkedStep("2·[1, 2] + 1·[3, -1]", LText("Weight column 1 by 2, column 2 by 1.", "Pesa colonna 1 per 2, colonna 2 per 1.")),
            WorkedStep("= [2+3, 4-1] = [5, 3]", LText("Exact same answer as row dot products!", "Identico risultato dei prodotti scalari per riga!"))
        ),
        mlConnection = LText(
            "Understanding Ax as weighted columns reveals immediately that solving Ax = b asks whether target b lies in the span of A's columns!",
            "Vedere Ax come colonne pesate mostra subito che risolvere Ax = b significa chiedersi se b sta nello span delle colonne di A!"
        ),
        commonMistake = LText(
            "Confusing matrix-vector dimensions: (m × n) matrix times (n,) vector outputs (m,) vector.",
            "Sbagliare la forma del risultato: (m × n) per (n,) produce un vettore di lunghezza m."
        ),
        keyTakeaways = listOf(
            LText("Ax always lives inside the span of A's columns.", "Ax appartiene sempre allo span delle colonne di A.")
        ),
        linkedLab = LabRoute.TRANSFORMS
    ),
    Lesson(
        id = "lad_systems_gauss",
        moduleId = "mod_la_deep",
        chapter = LText("Linear Systems", "Sistemi Lineari"),
        title = LText("Linear Systems & Gaussian Elimination", "Sistemi Lineari ed Eliminazione di Gauss"),
        summary = LText(
            "Solve multiple equations systematically using row swaps, scaling, and elimination.",
            "Risolvi sistemi di equazioni in modo sistematico con operazioni sulle righe."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 10,
        prerequisites = listOf("lad_matrix_vector"),
        objectives = listOf(
            LText("Write an augmented matrix [A | b] for a linear system.", "Scrivere la matrice aumentata [A | b] di un sistema."),
            LText("Eliminate entries below pivots to reach row-echelon form.", "Azzerare gli elementi sotto i pivot fino alla forma a scala.")
        ),
        intuition = LText(
            "Gaussian elimination systematically eliminates one variable at a time by subtracting scaled rows from lower rows, turning any tangled linear system into a neat staircase where the bottom line solves immediately and back-substitution unlocks the rest.",
            "L'eliminazione di Gauss elimina una variabile alla volta sottraendo multipli delle righe superiori, formando una scala facile da risolvere dal basso verso l'alto."
        ),
        analogy = LText(
            "Like knocking over dominoes backward: find z on row 3, plug z into row 2 to get y, then plug y and z into row 1 to get x.",
            "Come un domino al contrario: trovi z nell'ultima riga, poi risali trovando y e x."
        ),
        formula = "A\\mathbf{x} = \\mathbf{b} \\quad \\xrightarrow{\\text{Gauss}} \\quad U\\mathbf{x} = \\mathbf{c}",
        symbols = listOf(
            SymbolMeaning("pivot", LText("First non-zero entry in each row.", "Primo elemento non nullo di ogni riga."))
        ),
        workedExampleTitle = LText("Solve x + 2y = 5 and 3x + 4y = 11", "Risolvi x + 2y = 5 e 3x + 4y = 11"),
        workedSteps = listOf(
            WorkedStep("R2 ← R2 - 3·R1  →  0x - 2y = -4", LText("Eliminate x below pivot 1.", "Elimina x sotto il primo pivot.")),
            WorkedStep("y = 2, then x + 2(2) = 5 → x = 1", LText("Back-substitute to recover x = 1, y = 2.", "Sostituzione all'indietro: x = 1, y = 2."))
        ),
        numpy = NumPySnippet(
            "import numpy as np\nA = np.array([[1., 2.], [3., 4.]])\nb = np.array([5., 11.])\nprint(np.linalg.solve(A, b))  # [1. 2.]",
            LText("np.linalg.solve runs optimized LU Gaussian elimination under the hood!", "np.linalg.solve usa sotto il cofano l'eliminazione di Gauss con fattorizzazione LU!")
        ),
        mlConnection = LText(
            "Exact least-squares linear regression solves (XᵀX)w = Xᵀy using this exact numerical solver.",
            "La regressione lineare esatta risolve (XᵀX)w = Xᵀy con questo stesso risolutore."
        ),
        commonMistake = LText(
            "Forgetting to update the right-hand side vector b when adding/subtracting rows of A!",
            "Dimenticare di aggiornare anche il termine noto b durante le operazioni sulle righe!"
        ),
        keyTakeaways = listOf(
            LText("Three legal row operations preserve all solutions.", "Scambio, scala e combinazione lineare di righe mantengono le soluzioni.")
        ),
        linkedLab = LabRoute.MATRICES
    ),
    Lesson(
        id = "lad_rank_nullspace",
        moduleId = "mod_la_deep",
        chapter = LText("Linear Systems", "Sistemi Lineari"),
        title = LText("Rank, Column Space & Null Space", "Rango, Spazio Colonne e Nucleo (Null Space)"),
        summary = LText(
            "Count true independent dimensions of a matrix and see what vectors get squashed to zero.",
            "Conta le vere dimensioni indipendenti di una matrice e scopri quali vettori vengono azzerati."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 9,
        prerequisites = listOf("lad_systems_gauss", "lad_lin_indep"),
        objectives = listOf(
            LText("Connect matrix rank to pivot count after elimination.", "Collegare il rango al numero di pivot."),
            LText("Understand Rank-Nullity: rank(A) + nullity(A) = columns.", "Comprendere il teorema rango-nullità.")
        ),
        intuition = LText(
            "Rank is how many truly independent dimensions survive after matrix A transforms space (number of pivots!). Whatever dimensions get crushed completely onto the zero vector form the Null Space: vectors v where Av = 0.",
            "Il rango è il numero di dimensioni indipendenti che sopravvivono (i pivot). Le dimensioni schiacciate a zero formano il Null Space: i vettori v tali che Av = 0."
        ),
        analogy = LText(
            "Flattening a 3D cube onto a 2D shadow loses 1 dimension (nullity = 1) and keeps 2 dimensions (rank = 2). 2 + 1 = 3!",
            "L'ombra 2D di un cubo 3D mantiene rango 2 e perde 1 dimensione (nullità 1): 2 + 1 = 3!"
        ),
        formula = "\\text{rank}(A) + \\dim(\\text{Null}(A)) = n",
        symbols = listOf(
            SymbolMeaning("rank(A)", LText("Dimension of column space / row space.", "Dimensione spazio colonne / righe.")),
            SymbolMeaning("Null(A)", LText("All solutions to Ax = 0.", "Tutte le soluzioni di Ax = 0."))
        ),
        workedExampleTitle = LText("Rank of [[1, 2], [2, 4]]", "Rango di [[1, 2], [2, 4]]"),
        workedSteps = listOf(
            WorkedStep("R2 - 2·R1 gives [[1, 2], [0, 0]] → 1 pivot", LText("Rank = 1 (outputs live on a 1D line).", "Rango = 1: output su una retta.")),
            WorkedStep("Null(A): [-2, 1] maps to [0, 0] → nullity = 1", LText("Rank 1 + Nullity 1 = 2 columns ✓.", "Rango 1 + Nullità 1 = 2 colonne ✓."))
        ),
        mlConnection = LText(
            "Low-rank layers in deep networks exploit the fact that weights often act cleanly inside a much smaller rank r ≪ n.",
            "Gli strati low-rank sfruttano il fatto che i pesi vivono spesso in un sottospazio di rango molto piccolo."
        ),
        commonMistake = LText(
            "Confusing matrix size (say 5×4) with rank — if two columns duplicate others, rank can be 2, not 4.",
            "Confondere dimensione della matrice e rango: colonne duplicate riducono il rango."
        ),
        keyTakeaways = listOf(
            LText("Full rank means zero vectors lost to zero (invertible if square).", "Rango pieno su matrice quadrata implica invertibilità.")
        ),
        linkedLab = LabRoute.MATRICES
    ),
    Lesson(
        id = "lad_orthogonality",
        moduleId = "mod_la_deep",
        chapter = LText("Orthogonality & Decompositions", "Ortogonalità e Decomposizioni"),
        title = LText("Orthogonal Matrices & Qᵀ = Q⁻¹", "Matrici Ortogonali e Qᵀ = Q⁻¹"),
        summary = LText(
            "Rotations and reflections preserve all lengths and angles — and invert cleanly for free via transpose!",
            "Rotazioni e riflessioni conservano lunghezze e angoli — e si invertono gratis con la trasposta!"
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("la3_norms_proj", "lad_inverses"),
        objectives = listOf(
            LText("Check QᵀQ = I on orthonormal columns.", "Verificare QᵀQ = I su colonne ortonormali."),
            LText("Know why orthogonal transforms preserve norms and numerical stability.", "Capire perché le matrici ortogonali preservano le norme.")
        ),
        intuition = LText(
            "An orthogonal matrix Q has perpendicular columns each of exact length 1. Applying Q rotates or reflects space cleanly like a rigid glass block: lengths never stretch, angles never distort, and undoing Q is simply Qᵀ!",
            "Una matrice ortogonale Q ha colonne perpendicolari di lunghezza 1. Ruota o riflette lo spazio senza deformare distanze o angoli, e la sua inversa è semplicemente Qᵀ!"
        ),
        analogy = LText(
            "Turning your head doesn't shrink or warp any building outside — reversing the turn simply rotates the opposite direction.",
            "Girare la testa non deforma gli edifici: tornare indietro è la trasposta esatta."
        ),
        formula = "Q^{\\top}Q = I \\implies Q^{-1} = Q^{\\top},\\qquad \\|Q\\mathbf{x}\\|_2 = \\|\\mathbf{x}\\|_2",
        symbols = listOf(
            SymbolMeaning("Q", LText("Square matrix with orthonormal columns.", "Matrice quadrata con colonne ortonormali."))
        ),
        workedExampleTitle = LText("Check 90° rotation Q = [[0, -1], [1, 0]]", "Verifica rotazione 90° Q = [[0, -1], [1, 0]]"),
        workedSteps = listOf(
            WorkedStep("Col1·Col2 = 0·(-1) + 1·0 = 0; each norm = 1", LText("Columns are orthogonal and unit length.", "Colonne ortogonali e unitarie.")),
            WorkedStep("QᵀQ = [[1, 0], [0, 1]] = I", LText("So Q⁻¹ = Qᵀ = [[0, 1], [-1, 0]] (-90° rotation)!", "Quindi Q⁻¹ = Qᵀ (rotazione -90°)!"))
        ),
        mlConnection = LText(
            "PCA eigenvectors, orthogonal weight initialization in RNNs, and Householder reflections rely on orthogonal matrices because gradients neither explode nor vanish across them.",
            "Gli autovettori PCA e l'inizializzazione ortogonale delle reti mantengono stabili i gradienti perché ‖Qx‖ = ‖x‖."
        ),
        commonMistake = LText(
            "Calling any matrix with perpendicular columns orthogonal even if lengths aren't 1 (must normalize columns first!).",
            "Chiamare ortogonale una matrice le cui colonne perpendicolari non hanno lunghezza unitaria 1."
        ),
        keyTakeaways = listOf(
            LText("Orthogonal = perpendicular + length 1 columns.", "Ortogonale = colonne perpendicolari di norma 1."),
            LText("Inverting Q costs zero linear solves: just transpose!", "Invertire Q costa zero fatica: basta trasporre!")
        ),
        linkedLab = LabRoute.TRANSFORMS
    ),
    Lesson(
        id = "lad_gram_schmidt",
        moduleId = "mod_la_deep",
        chapter = LText("Orthogonality & Decompositions", "Ortogonalità e Decomposizioni"),
        title = LText("Gram–Schmidt & QR Factorization", "Gram–Schmidt e Fattorizzazione QR"),
        summary = LText(
            "Turn any crooked basis into clean perpendicular unit vectors step by step.",
            "Trasforma qualsiasi base obliqua in vettori perpendicolari unitari passo dopo passo."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("lad_orthogonality"),
        objectives = listOf(
            LText("Subtract vector projections to make vectors orthogonal.", "Sottrarre la proiezione per rendere ortogonali i vettori."),
            LText("Recognize A = QR as orthogonalizing columns of A.", "Riconoscere A = QR come ortogonalizzazione delle colonne.")
        ),
        intuition = LText(
            "Given tilted vectors a₁ and a₂, normalize a₁ to get q₁. Then remove the shadow of a₂ lying along q₁ — whatever remainder survives is automatically 90° perpendicular to q₁! Normalize that remainder to get q₂.",
            "Normalizza a₁ per ottenere q₁. Sottrai da a₂ la sua proiezione su q₁: ciò che resta è automaticamente perpendicolare a q₁!"
        ),
        analogy = LText(
            "Aligning two tilted wooden rulers at a clean 90° corner by trimming away the overlap along the first ruler.",
            "Raddrizzare due aste oblique a 90° togliendo la componente parallela alla prima."
        ),
        formula = "\\mathbf{u}_2 = \\mathbf{a}_2 - (\\mathbf{a}_2\\cdot\\mathbf{q}_1)\\mathbf{q}_1,\\qquad A = QR",
        symbols = listOf(
            SymbolMeaning("Q", LText("Orthonormal basis columns.", "Colonne ortonormali.")),
            SymbolMeaning("R", LText("Upper-triangular coordinate weights.", "Matrice triangolare superiore."))
        ),
        workedExampleTitle = LText("Orthogonalize a₁ = [3, 0] and a₂ = [2, 4]", "Ortogonalizza a₁ = [3, 0] e a₂ = [2, 4]"),
        workedSteps = listOf(
            WorkedStep("q₁ = [3, 0] / 3 = [1, 0]", LText("First unit direction.", "Prima direzione unitaria.")),
            WorkedStep("u₂ = [2, 4] - (2·1)[1, 0] = [0, 4] → q₂ = [0, 1]", LText("Projection along x removed, leaving pure y!", "Proiezione lungo x rimossa: resta puro asse y!"))
        ),
        numpy = NumPySnippet(
            "import numpy as np\nA = np.array([[3., 2.], [0., 4.]])\nQ, R = np.linalg.qr(A)\nprint(np.round(Q.T @ Q, 4))  # Identity!",
            LText("np.linalg.qr computes numerically stable QR factorization directly.", "np.linalg.qr calcola la fattorizzazione QR in modo numericamente stabile.")
        ),
        mlConnection = LText(
            "QR solves linear least squares cleanly when XᵀX is poorly conditioned, and drives eigenvalue algorithms internally.",
            "QR risolve i minimi quadrati in modo stabile ed è alla base degli algoritmi per gli autovalori."
        ),
        commonMistake = LText(
            "Forgetting to normalize q₁ BEFORE projecting, or normalizing only at the wrong step.",
            "Dimenticare di normalizzare q₁ prima di usarlo nella proiezione."
        ),
        keyTakeaways = listOf(
            LText("Subtract projection along previous unit axes, then normalize.", "Sottrai la proiezione sugli assi precedenti, poi normalizza.")
        ),
        linkedLab = LabRoute.VECTORS
    ),
    Lesson(
        id = "lad_symmetric_spd",
        moduleId = "mod_la_deep",
        chapter = LText("Spectral & Matrix Families", "Famiglie Spettrali"),
        title = LText("Symmetric & Positive Definite Matrices", "Matrici Simmetriche e Definite Positive"),
        summary = LText(
            "Why covariance matrices (XᵀX) always have real eigenvalues and perpendicular eigenvectors.",
            "Perché le matrici di covarianza (XᵀX) hanno sempre autovalori reali e autovettori perpendicolari."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("la5_transforms_eigen", "lad_orthogonality"),
        objectives = listOf(
            LText("Identify symmetric matrices A = Aᵀ and XᵀX products.", "Riconoscere matrici simmetriche A = Aᵀ e prodotti XᵀX."),
            LText("Understand positive definiteness vᵀAv > 0 as a smooth convex bowl.", "Capire vᵀAv > 0 come una ciotola convessa liscia.")
        ),
        intuition = LText(
            "Symmetric matrices (mirror images across the main diagonal) are the royalty of Linear Algebra: the Spectral Theorem guarantees they ALWAYS have real eigenvalues and orthogonal eigenvectors! Plus, any covariance matrix XᵀX satisfies vᵀ(XᵀX)v = ‖Xv‖² ≥ 0, meaning zero negative eigenvalues.",
            "Le matrici simmetriche (A = Aᵀ) hanno SEMPRE autovalori reali e autovettori perpendicolari! Inoltre XᵀX ha autovalori sempre ≥ 0."
        ),
        analogy = LText(
            "An oval bowl on a hill: its longest and shortest symmetry axes always meet at a crisp 90° angle (orthogonal eigenvectors!).",
            "Una ciotola ovale: i suoi assi principale e secondario formano sempre un angolo retto di 90°."
        ),
        formula = "A = Q \\Lambda Q^{\\top} \\qquad \\mathbf{x}^{\\top} A \\mathbf{x} > 0\\; (\\forall\\, \\mathbf{x} \\neq 0)",
        symbols = listOf(
            SymbolMeaning("\\Lambda", LText("Diagonal matrix of real eigenvalues λᵢ.", "Matrice diagonale degli autovalori reali."))
        ),
        workedExampleTitle = LText("Check quadratic form for A = [[2, 0], [0, 5]]", "Verifica forma quadratica per A = [[2, 0], [0, 5]]"),
        workedSteps = listOf(
            WorkedStep("xᵀAx = 2x₁² + 5x₂² > 0", LText("Positive for all non-zero [x₁, x₂] → strictly positive definite!", "Positiva per ogni vettore non nullo → definita positiva!"))
        ),
        mlConnection = LText(
            "Covariance matrices in PCA, Gaussian ellipses, kernel matrices in SVMs, and Hessian matrices at clean minima are symmetric positive semi-definite!",
            "Matrici di covarianza nella PCA, kernel SVM e Hessiane nei minimi sono simmetriche semidefinite positive!"
        ),
        commonMistake = LText(
            "Assuming every square matrix has perpendicular eigenvectors — only normal/symmetric matrices guarantee orthogonal eigenvectors!",
            "Credere che ogni matrice quadrata abbia autovettori ortogonali: vale solo per matrici simmetriche/normali!"
        ),
        keyTakeaways = listOf(
            LText("A = Aᵀ guarantees real eigenvalues and perpendicular eigenvectors.", "A = Aᵀ garantisce autovalori reali e autovettori ortogonali.")
        ),
        linkedLab = LabRoute.PCA_DIM
    ),
    Lesson(
        id = "lad_svd_intro",
        moduleId = "mod_la_deep",
        chapter = LText("Spectral & Decompositions", "Decomposizioni Spettrali"),
        title = LText("Singular Value Decomposition (SVD)", "Decomposizione ai Valori Singolari (SVD)"),
        summary = LText(
            "Generalize eigendecomposition to ANY rectangular data matrix — rotate, stretch along axes, rotate again.",
            "Estendi gli autovettori a QUALSIASI matrice rettangolare: ruota, scala sugli assi, ruota di nuovo."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 10,
        prerequisites = listOf("lad_symmetric_spd"),
        objectives = listOf(
            LText("Read the shapes inside A = U Σ Vᵀ.", "Leggere le shape di U, Σ e Vᵀ in A = U Σ Vᵀ."),
            LText("Connect singular values σᵢ to eigenvalues of AᵀA.", "Collegare i valori singolari σᵢ agli autovalori di AᵀA.")
        ),
        intuition = LText(
            "Eigenvectors only exist for square matrices. What about a 1000×20 dataset table? SVD solves it! ANY matrix A equals an input rotation Vᵀ, pure nonnegative coordinate scaling Σ (singular values σ₁ ≥ σ₂ ≥ ... ≥ 0), and an output rotation U.",
            "Gli autovettori valgono solo per matrici quadrate. Per un dataset rettangolare 1000×20 c'è la SVD: OGNI matrice A è rotazione Vᵀ, scala su assi Σ e rotazione finale U."
        ),
        analogy = LText(
            "Turn any sheet of dough to align its grain (Vᵀ), roll it along North/East axes by σ₁ and σ₂ (Σ), then rotate it onto the baking tray (U).",
            "Orienta il foglio (Vᵀ), stira lungo assi principali di σ₁ e σ₂ (Σ), poi ruota nella posizione finale (U)."
        ),
        formula = "A_{m\\times n} = U_{m\\times m}\\,\\Sigma_{m\\times n}\\,V^{\\top}_{n\\times n}",
        symbols = listOf(
            SymbolMeaning("U, V", LText("Orthogonal matrices (left/right singular vectors).", "Matrici ortogonali di output e input.")),
            SymbolMeaning("\\sigma_i", LText("Singular values sorted largest to smallest (σᵢ = √λᵢ).", "Valori singolari ordinati dal maggiore al minore."))
        ),
        workedExampleTitle = LText("Diagonal scaling SVD check", "Verifica SVD su matrice diagonale"),
        workedSteps = listOf(
            WorkedStep("A = [[5, 0], [0, 2]] → σ₁ = 5, σ₂ = 2", LText("Singular values directly expose true gain factors.", "I valori singolari mostrano subito i guadagni lungo gli assi."))
        ),
        numpy = NumPySnippet(
            "import numpy as np\nA = np.array([[1., 2., 3.], [4., 5., 6.]])\nU, s, Vt = np.linalg.svd(A, full_matrices=False)\nprint(np.round(s, 2))  # [9.51 0.77]",
            LText("Notice full_matrices=False keeps shapes compact and fast!", "full_matrices=False mantiene le matrici compatte e veloci!")
        ),
        mlConnection = LText(
            "SVD powers stable PCA implementations, collaborative filtering recommender systems, pseudoinverses, and LLM model compression!",
            "La SVD alimenta PCA stabile, sistemi di raccomandazione, pseudoinverse e compressione di LLM!"
        ),
        commonMistake = LText(
            "Forgetting that np.linalg.svd returns Vᵀ already transposed, not V!",
            "Dimenticare che np.linalg.svd restituisce già Vᵀ trasposta, non V!"
        ),
        keyTakeaways = listOf(
            LText("SVD works on EVERY matrix, square or rectangular.", "La SVD funziona su QUALSIASI matrice."),
            LText("Top singular values carry the strongest signal.", "I primi valori singolari portano quasi tutto il segnale.")
        ),
        linkedLab = LabRoute.PCA_DIM
    ),
    Lesson(
        id = "lad_low_rank",
        moduleId = "mod_la_deep",
        chapter = LText("Spectral & Decompositions", "Decomposizioni Spettrali"),
        title = LText("Low-Rank Approximation & LoRA", "Approssimazione Low-Rank e LoRA"),
        summary = LText(
            "Keep only the top k singular values to compress images and fine-tune massive LLMs cheaply.",
            "Tieni solo i primi k valori singolari per comprimere immagini e fare fine-tuning leggero di LLM."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("lad_svd_intro"),
        objectives = listOf(
            LText("Calculate parameter savings of factorizing d×d into (d×r)·(r×d).", "Calcolare il risparmio di parametri fattorizzando d×d in (d×r)·(r×d)."),
            LText("See how LoRA adds ΔW = B·A to frozen weights.", "Capire come LoRA aggiunge ΔW = B·A ai pesi congelati.")
        ),
        intuition = LText(
            "Because singular values shrink rapidly (σ₁ ≫ σ₅₀), keeping just the top k rank-1 pieces reconstructs 95%+ of an image or weight update with a tiny fraction of memory! That exact trick is LoRA in modern AI.",
            "Poiché i valori singolari decrescono in fretta, tenere solo i primi k componenti cattura >95% dell'informazione! È esattamente il principio di LoRA negli LLM."
        ),
        analogy = LText(
            "Instead of rewriting a 4000×4000 encyclopedia of weight changes (16M numbers), write two thin index booklets 4000×8 + 8×4000 (only 64k numbers!).",
            "Invece di aggiornare 16 milioni di pesi 4000×4000, addestri due matrici sottili 4000×8 e 8×4000 (solo 64 mila parametri!)."
        ),
        formula = "W = W_0 + \\Delta W \\approx W_0 + B_{d\\times r} A_{r\\times d} \\quad (r \\ll d)",
        symbols = listOf(
            SymbolMeaning("r", LText("Small rank hyperparameter (e.g., 4, 8, 16).", "Rango ridotto r (es. 4, 8, 16)."))
        ),
        workedExampleTitle = LText("Parameter count for 1024×1024 layer with rank r = 8", "Parametri per strato 1024×1024 con r = 8"),
        workedSteps = listOf(
            WorkedStep("Full matrix: 1024 × 1024 = 1,048,576 params", LText("Over 1 million weights per layer.", "Oltre 1 milione di pesi.")),
            WorkedStep("LoRA B(1024×8) + A(8×1024) = 16,384 params (64× smaller!)", LText("Saves 98.4% optimizer memory!", "Risparmia il 98,4% di memoria!"))
        ),
        mlConnection = LText(
            "Low-Rank Adaptation (LoRA) lets laptops fine-tune multi-billion-parameter LLMs by freezing base weights W₀ and training only tiny A and B matrices.",
            "LoRA consente il fine-tuning di grandi LLM congelando W₀ e addestrando solo le piccole matrici A e B."
        ),
        commonMistake = LText(
            "Initializing BOTH A and B to zero in LoRA — then gradients stay zero! Usually A starts random Gaussian and B starts at 0 so ΔW=0 initially.",
            "Inizializzare sia A sia B a zero: il gradiente sarebbe nullo!"
        ),
        keyTakeaways = listOf(
            LText("Keeping top k singular triples yields the best rank-k approximation.", "I primi k componenti danno la migliore approssimazione di rango k.")
        ),
        linkedLab = LabRoute.PCA_DIM
    ),
    Lesson(
        id = "lad_norms_cond",
        moduleId = "mod_la_deep",
        chapter = LText("Numerical Stability", "Stabilità Numerica"),
        title = LText("Condition Numbers & Numerical Stability", "Numero di Condizionamento e Stabilità"),
        summary = LText(
            "Why scaled features train smoothly while poorly scaled matrices amplify tiny rounding errors.",
            "Perché le feature scalate convergono meglio mentre matrici mal condizionate amplificano errori numerici."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 8,
        prerequisites = listOf("lad_svd_intro"),
        objectives = listOf(
            LText("Compute condition number κ = σ_max / σ_min.", "Calcolare il condizionamento κ = σ_max / σ_min."),
            LText("See how feature scaling lowers κ directly.", "Vedere come lo scaling abbassa κ.")
        ),
        intuition = LText(
            "If one direction stretches by 10,000 and another by 0.01, their ratio κ = 1,000,000 creates an ultra-skinny canyon! Gradient descent zig-zags violently across walls, and linear solvers amplify tiny noise by a million times.",
            "Se una direzione scala di 10.000 e un'altra di 0,01, il rapporto κ crea un canyon strettissimo: la discesa del gradiente oscilla e gli errori numerici si amplificano."
        ),
        analogy = LText(
            "Measuring house size in square millimeters (millions) and bedrooms in units (1–5) tilts the loss valley into a razor-thin trench.",
            "Misurare i mq in millimetri quadrati e le stanze in unità trasforma la loss in un burrone sbilanciato."
        ),
        formula = "\\kappa(A) = \\frac{\\sigma_{\\max}}{\\sigma_{\\min}}",
        symbols = listOf(
            SymbolMeaning("\\kappa(A)", LText("Ideal is 1.0 (orthogonal). Huge κ warns of instability.", "Ideale = 1,0 (ortogonale). κ grande segnala instabilità."))
        ),
        workedExampleTitle = LText("Compare κ([[1000, 0], [0, 1]]) vs identity", "Confronta κ([[1000, 0], [0, 1]]) vs identità"),
        workedSteps = listOf(
            WorkedStep("κ = 1000 / 1 = 1000 (zig-zag valley)", LText("Needs tiny learning rate for steep axis, slows flat axis.", "Richiede passo minuscolo ed è lento.")),
            WorkedStep("After feature scaling: [[1, 0], [0, 1]] → κ = 1", LText("Round symmetric bowl — converges straight to center!", "Ciotola rotonda: converge dritto al centro!"))
        ),
        mlConnection = LText(
            "Standardization (z-score), BatchNorm, and Adam all fight high condition numbers to make optimization fast and stable.",
            "Standardizzazione, BatchNorm e Adam combattono proprio gli alti numeri di condizionamento."
        ),
        commonMistake = LText(
            "Ignoring feature scales when debugging slow or NaN-exploding training.",
            "Ignorare la scala delle feature quando l'addestramento diverge o è lento."
        ),
        keyTakeaways = listOf(
            LText("Closer κ to 1 = faster gradient descent + cleaner inversion.", "κ vicino a 1 = discesa del gradiente più veloce e stabile.")
        ),
        linkedLab = LabRoute.CALCULUS
    )
)
