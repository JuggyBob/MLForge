package com.example.core.data

import com.example.core.localization.LText

val deepLinearAlgebraModule = CurriculumModule(
    id = "mod_la_deep",
    stageNumber = 11,
    title = LText("Linear Algebra Deep Dive", "Algebra Lineare Approfondita"),
    subtitle = LText(
        "Focused lessons on matrix multiplication, shapes, inverses, determinants & eigenvectors",
        "Lezioni mirate su prodotto tra matrici, forme, inverse, determinanti e autovettori"
    ),
    difficulty = Difficulty.INTERMEDIATE,
    lessons = listOf(
        Lesson(
            id = "lad_scalars_tensors",
            moduleId = "mod_la_deep",
            chapter = LText("Structures & Shapes", "Strutture e Dimensioni"),
            title = LText("Scalars, Vectors, Matrices & Tensors", "Scalari, Vettori, Matrici e Tensori"),
            summary = LText(
                "Learn the exact shape vocabulary used across mathematics, NumPy, and deep learning.",
                "Impara il vocabolario esatto delle forme usato in matematica, NumPy e deep learning."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("la1_vectors"),
            objectives = listOf(
                LText("Distinguish 0D scalars, 1D vectors, 2D matrices, and 3D+ tensors", "Distinguere scalari 0D, vettori 1D, matrici 2D e tensori 3D+"),
                LText("Read shape tuples like (rows, cols) effortlessly", "Leggere le shape come (righe, colonne) senza sforzo")
            ),
            intuition = LText(
                "Think of data containers nested like boxes. A single number is a scalar. A row of numbers is a vector. A table of numbers is a matrix. A stack of tables (like RGB color channels of an image) is a 3D tensor.",
                "Immagina contenitori di numeri annidati come scatole. Un solo numero è uno scalare. Una lista è un vettore. Una tabella è una matrice. Una pila di tabelle (es. canali RGB) è un tensore 3D."
            ),
            analogy = LText(
                "One pixel brightness = scalar. One row of pixels = vector. One grayscale photo = matrix. One color photo = 3D tensor (H, W, 3).",
                "La luminosità di un pixel = scalare. Una riga = vettore. Una foto in bianco e nero = matrice. Una foto a colori = tensore 3D (H, W, 3)."
            ),
            formula = "s \\in \\mathbb{R},\\quad \\mathbf{v} \\in \\mathbb{R}^n,\\quad A \\in \\mathbb{R}^{m \\times n}",
            symbols = listOf(
                SymbolMeaning("s", LText("Scalar (0D, single number)", "Scalare (0D, singolo numero)")),
                SymbolMeaning("v", LText("Vector of length n (1D)", "Vettore di lunghezza n (1D)")),
                SymbolMeaning("A", LText("Matrix with m rows and n columns (2D)", "Matrice con m righe e n colonne (2D)"))
            ),
            workedExampleTitle = LText("Checking real ML tensor shapes", "Verifica di shape reali nel ML"),
            workedSteps = listOf(
                WorkedStep("x = [2.5, 1.0, 3.2]", LText("1 feature vector with shape (3,).", "1 vettore di feature con shape (3,).")),
                WorkedStep("X: (100, 3)", LText("100 examples, each having 3 features.", "100 esempi, ciascuno con 3 feature.")),
                WorkedStep("img: (28, 28, 1)", LText("1 grayscale MNIST digit image as a 3D tensor.", "1 immagine MNIST in scala di grigi come tensore 3D."))
            ),
            numpy = NumPySnippet(
                "import numpy as np\nx = np.array([2.5, 1.0, 3.2])\nprint(x.shape)  # (3,)\nA = np.zeros((4, 2))\nprint(A.shape)  # (4, 2)",
                LText("In NumPy, .shape always lists (rows, columns) for 2D arrays.", "In NumPy, .shape elenca sempre (righe, colonne) per gli array 2D.")
            ),
            mlConnection = LText(
                "Most neural network bugs are shape mismatches. Knowing shapes before multiplying saves hours of debugging.",
                "La maggior parte dei bug nelle reti neurali nasce da shape incompatibili."
            ),
            commonMistake = LText(
                "Confusing shape (3,) with (3, 1). They hold the same numbers but behave differently in matrix multiplication and broadcasting.",
                "Confondere shape (3,) con (3, 1): contengono gli stessi numeri ma si comportano diversamente nel broadcasting."
            ),
            keyTakeaways = listOf(
                LText("Always read matrix shape as rows × columns.", "Leggi sempre la shape come righe × colonne."),
                LText("A dataset table is normally (samples, features).", "Una tabella dati ha di solito forma (esempi, feature).")
            ),
            linkedLab = LabRoute.MATRICES,
            check = KnowledgeCheck(
                question = LText("A dataset has 50 houses and 4 measurements per house. What is its matrix shape?", "Un dataset ha 50 case e 4 misure per casa. Qual è la sua shape?"),
                options = listOf(LText("(50, 4)", "(50, 4)"), LText("(4, 50)", "(4, 50)"), LText("(54,)", "(54,)")),
                correctIndex = 0,
                hint = LText("Rows are samples; columns are features.", "Le righe sono gli esempi; le colonne le feature."),
                explanation = LText("50 rows (houses) by 4 columns (features) gives shape (50, 4).", "50 righe per 4 colonne danno shape (50, 4).")
            )
        ),
        Lesson(
            id = "lad_mat_indexing",
            moduleId = "mod_la_deep",
            chapter = LText("Matrix Basics", "Basi delle Matrici"),
            title = LText("Matrix Indexing, Rows, Columns & Transpose", "Indicizzazione, Righe, Colonne e Trasposta"),
            summary = LText(
                "Read any entry A_ij reliably and understand how transpose swaps rows and columns.",
                "Leggi con sicurezza ogni elemento A_ij e capisci come la trasposta scambia righe e colonne."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("lad_scalars_tensors"),
            objectives = listOf(
                LText("Locate entry A[i, j] in both math (1-based) and NumPy (0-based)", "Individuare A[i, j] sia in matematica (da 1) sia in NumPy (da 0)"),
                LText("Compute the transpose A^T and predict its shape", "Calcolare la trasposta A^T e prevederne la shape")
            ),
            intuition = LText(
                "Think of a matrix like a spreadsheet. First choose the row (down), then the column (across). Transposing flips the table diagonally so every row becomes a column.",
                "Pensa a una matrice come un foglio Excel: prima la riga, poi la colonna. La trasposta ribalta la tabella sulla diagonale: ogni riga diventa colonna."
            ),
            analogy = LText(
                "Like rotating a calendar so weekdays run down the left instead of across the top.",
                "Come ruotare un calendario così che i giorni scendano in verticale invece che in orizzontale."
            ),
            formula = "(A^{\\top})_{ji} = A_{ij}",
            symbols = listOf(
                SymbolMeaning("A_{ij}", LText("Row i, column j entry", "Elemento alla riga i, colonna j")),
                SymbolMeaning("A^{\\top}", LText("Transpose of A (shape n×m if A is m×n)", "Trasposta di A (shape n×m se A è m×n)"))
            ),
            workedExampleTitle = LText("Transposing a 2×3 matrix", "Trasposizione di una matrice 2×3"),
            workedSteps = listOf(
                WorkedStep("A = [[1, 2, 3], [4, 5, 6]]", LText("Shape is (2, 3): 2 rows, 3 columns.", "Shape (2, 3): 2 righe, 3 colonne.")),
                WorkedStep("A^T = [[1, 4], [2, 5], [3, 6]]", LText("Row 1 becomes column 1; new shape is (3, 2).", "La riga 1 diventa colonna 1; nuova shape (3, 2)."))
            ),
            numpy = NumPySnippet(
                "A = np.array([[1, 2, 3], [4, 5, 6]])\nprint(A[1, 2])  # 6 (0-based!)\nprint(A.T.shape)  # (3, 2)",
                LText("Remember Python indexes start at 0, while textbooks start at 1.", "Ricorda: Python parte da 0, i libri di testo da 1.")
            ),
            mlConnection = LText(
                "Linear regression weights and dot-product layers constantly transpose matrices like X^T X.",
                "La regressione lineare usa continuamente trasposte come X^T X."
            ),
            commonMistake = LText(
                "Swapping row and column indices (reading A[2,1] as row 1, col 2). Remember: Row then Column ('RC car').",
                "Invertire riga e colonna: ricorda sempre prima Riga poi Colonna."
            ),
            keyTakeaways = listOf(
                LText("Transpose turns shape (m, n) into (n, m).", "La trasposta trasforma (m, n) in (n, m)."),
                LText("(A^T)^T = A.", "(A^T)^T = A.")
            ),
            linkedLab = LabRoute.MATRICES
        ),
        Lesson(
            id = "lad_matmul_rowcol",
            moduleId = "mod_la_deep",
            chapter = LText("Matrix Multiplication", "Moltiplicazione tra Matrici"),
            title = LText("Matrix Multiplication I: Row × Column", "Prodotto tra Matrici I: Riga × Colonna"),
            summary = LText(
                "Every single entry of C = A·B is simply one dot product between a row of A and a column of B.",
                "Ogni elemento di C = A·B è semplicemente il prodotto scalare tra una riga di A e una colonna di B."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 9,
            prerequisites = listOf("la2_dot_product", "lad_mat_indexing"),
            objectives = listOf(
                LText("Compute every entry of a 2×2 matrix product by hand", "Calcolare a mano ogni elemento di un prodotto 2×2"),
                LText("Connect matrix multiplication directly to dot products", "Collegare il prodotto tra matrici al prodotto scalare")
            ),
            intuition = LText(
                "Matrix multiplication is NOT multiplying matching cells one by one. Instead, each output cell measures how strongly a row of the first matrix aligns with a column of the second matrix.",
                "Il prodotto tra matrici NON moltiplica celle corrispondenti. Ogni cella misura quanto una riga della prima matrice si allinea con una colonna della seconda."
            ),
            analogy = LText(
                "A recipe sheet (rows = dishes, cols = ingredients) times a price list (rows = ingredients, cols = stores) gives total cost per dish per store.",
                "Una tabella ricette × ingredienti moltiplicata per ingredienti × negozi dà il costo di ogni piatto in ogni negozio."
            ),
            formula = "C_{ij} = \\sum_{k=1}^{n} A_{ik} B_{kj}",
            symbols = listOf(
                SymbolMeaning("C_{ij}", LText("Output entry at row i, column j", "Elemento di output alla riga i, colonna j")),
                SymbolMeaning("k", LText("Shared inner index summed over all n terms", "Indice interno condiviso sommato su n termini"))
            ),
            workedExampleTitle = LText("Computing all 4 entries of A × B", "Calcolo dei 4 elementi di A × B"),
            workedSteps = listOf(
                WorkedStep("C_{11} = [1, 2] · [5, 7] = 5 + 14 = 19", LText("Row 1 of A dotted with Column 1 of B.", "Riga 1 di A per Colonna 1 di B.")),
                WorkedStep("C_{12} = [1, 2] · [6, 8] = 6 + 16 = 22", LText("Row 1 of A dotted with Column 2 of B.", "Riga 1 di A per Colonna 2 di B.")),
                WorkedStep("C_{21} = [3, 4] · [5, 7] = 15 + 28 = 43", LText("Row 2 of A dotted with Column 1 of B.", "Riga 2 di A per Colonna 1 di B.")),
                WorkedStep("C_{22} = [3, 4] · [6, 8] = 18 + 32 = 50", LText("Row 2 of A dotted with Column 2 of B.", "Riga 2 di A per Colonna 2 di B."))
            ),
            numpy = NumPySnippet(
                "A = np.array([[1, 2], [3, 4]])\nB = np.array([[5, 6], [7, 8]])\nC = A @ B  # matrix multiplication\n# NOT A * B (which is elementwise!)",
                LText("Always use @ or np.matmul for matrix multiplication in NumPy.", "Usa sempre @ o np.matmul per il prodotto matriciale in NumPy.")
            ),
            mlConnection = LText(
                "One neural network dense layer computes Y = X @ W + b — computing hundreds of neuron dot products simultaneously.",
                "Uno strato denso di una rete neurale calcola Y = X @ W + b tutto in un solo colpo."
            ),
            commonMistake = LText(
                "Writing A * B instead of A @ B in NumPy multiplies cell-by-cell (Hadamard product), not matrix multiplication.",
                "Scrivere A * B invece di A @ B fa il prodotto cella per cella."
            ),
            keyTakeaways = listOf(
                LText("Entry (i, j) = row i of A dotted with col j of B.", "Elemento (i, j) = riga i di A · colonna j di B."),
                LText("Use @ in Python/NumPy for matrix multiplication.", "Usa @ in Python/NumPy per il prodotto matriciale.")
            ),
            linkedLab = LabRoute.MATRICES,
            check = KnowledgeCheck(
                question = LText("If A = [[1, 2], [0, 1]] and B = [[3, 0], [4, 2]], what is C₁₁?", "Se A = [[1, 2], [0, 1]] e B = [[3, 0], [4, 2]], quanto vale C₁₁?"),
                options = listOf(LText("11", "11"), LText("3", "3"), LText("8", "8")),
                correctIndex = 0,
                hint = LText("Multiply row 1 [1, 2] by column 1 [3, 4].", "Moltiplica riga 1 [1, 2] per colonna 1 [3, 4]."),
                explanation = LText("1×3 + 2×4 = 3 + 8 = 11.", "1×3 + 2×4 = 3 + 8 = 11.")
            )
        ),
        Lesson(
            id = "lad_matmul_shapes",
            moduleId = "mod_la_deep",
            chapter = LText("Matrix Multiplication", "Moltiplicazione tra Matrici"),
            title = LText("Matrix Multiplication II: Shapes & Order", "Prodotto tra Matrici II: Dimensioni e Ordine"),
            summary = LText(
                "Master the inner-dimension compatibility rule and why A·B ≠ B·A in general.",
                "Padroneggia la regola delle dimensioni interne e perché in generale A·B ≠ B·A."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("lad_matmul_rowcol"),
            objectives = listOf(
                LText("Predict output shape (m, n) @ (n, p) = (m, p) immediately", "Prevedere subito la shape finale (m, p)"),
                LText("Explain why order matters (non-commutativity)", "Spiegare perché l'ordine conta")
            ),
            intuition = LText(
                "Two matrices can only multiply when the number of columns in the first equals the number of rows in the second. Those matching inner numbers 'cancel out' to leave the outer dimensions.",
                "Due matrici si possono moltiplicare solo se le colonne della prima uguagliano le righe della seconda. I numeri interni si annullano e restano quelli esterni."
            ),
            analogy = LText(
                "Domino tiles: [m | n] connects to [n | p] only when the touching sides match, giving [m | p].",
                "Come tessere del domino: [m | n] si collega a [n | p] solo se i lati interni coincidono."
            ),
            formula = "(m \\times n)(n \\times p) = (m \\times p)",
            symbols = listOf(
                SymbolMeaning("n", LText("Must match on both matrices (inner dim)", "Deve coincidere su entrambe (dim. interna)")),
                SymbolMeaning("m, p", LText("Become output rows and columns (outer dims)", "Diventano righe e colonne finali"))
            ),
            workedExampleTitle = LText("Checking valid & invalid products", "Verifica di prodotti validi e non validi"),
            workedSteps = listOf(
                WorkedStep("(3×2) @ (2×5) → (3×5)", LText("Valid: inner 2 matches 2.", "Valido: i 2 interni coincidono.")),
                WorkedStep("(2×3) @ (2×5) → ERROR", LText("Invalid: inner 3 ≠ 2.", "Non valido: 3 ≠ 2."))
            ),
            mlConnection = LText(
                "In a neural layer with batch X of shape (32, 784) and weights W of shape (784, 128), output is (32, 128).",
                "Un batch (32, 784) per pesi (784, 128) produce (32, 128)."
            ),
            commonMistake = LText(
                "Assuming A·B equals B·A like normal numbers. Rotating then shearing differs from shearing then rotating!",
                "Pensare che A·B = B·A: ruotare poi inclinare è diverso da inclinare poi ruotare!"
            ),
            keyTakeaways = listOf(
                LText("Inner numbers must match; outer numbers form the result.", "Le dimensioni interne devono coincidere; le esterne danno il risultato."),
                LText("Matrix multiplication is generally NOT commutative.", "Il prodotto matriciale NON è in generale commutativo.")
            ),
            linkedLab = LabRoute.TRANSFORMS
        ),
        Lesson(
            id = "lad_determinant",
            moduleId = "mod_la_deep",
            chapter = LText("Transformations", "Trasformazioni"),
            title = LText("Determinants & Area Scaling", "Determinanti e Scala dell'Area"),
            summary = LText(
                "See the determinant geometrically as the factor by which a transformation stretches or flips space.",
                "Vedi il determinante geometricamente come il fattore con cui una trasformazione dilata o ribalta lo spazio."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("lad_matmul_shapes"),
            objectives = listOf(
                LText("Calculate the 2×2 determinant ad - bc", "Calcolare il determinante 2×2 ad - bc"),
                LText("Interpret det(A) = 0 as collapsing space", "Interpretare det(A) = 0 come collasso dello spazio")
            ),
            intuition = LText(
                "Draw a 1×1 unit square on graph paper. Apply matrix A to every corner. The determinant is the signed area of the new parallelogram!",
                "Disegna un quadrato 1×1 sul piano e applica la matrice A. Il determinante è l'area con segno del nuovo parallelogramma!"
            ),
            analogy = LText(
                "If det = 2, the matrix doubles areas. If det = -1, it flips orientation like a mirror. If det = 0, it squashes 2D into a flat line.",
                "Se det = 2, raddoppia l'area. Se det = -1, ribalta l'orientamento. Se det = 0, schiaccia tutto su una linea."
            ),
            formula = "\\det\\begin{bmatrix} a & b \\\\ c & d \\end{bmatrix} = ad - bc",
            symbols = listOf(
                SymbolMeaning("ad", LText("Main diagonal product", "Prodotto diagonale principale")),
                SymbolMeaning("bc", LText("Anti-diagonal product", "Prodotto diagonale secondaria"))
            ),
            workedExampleTitle = LText("Area of a scaled & sheared grid", "Area di una griglia scalata"),
            workedSteps = listOf(
                WorkedStep("A = [[3, 1], [0, 2]]", LText("Upper-triangular matrix stretching x by 3, y by 2.", "Matrice che scala x di 3 e y di 2.")),
                WorkedStep("det(A) = 3·2 - 1·0 = 6", LText("Every unit square becomes area 6.", "Ogni quadrato unitario diventa area 6."))
            ),
            mlConnection = LText(
                "Gaussian probability densities divide by √det(Σ), measuring how spread out the data cloud is.",
                "La densità gaussiana divide per √det(Σ) per misurare il volume della nuvola di dati."
            ),
            commonMistake = LText(
                "Thinking a zero determinant means the matrix is all zeros. Even [[1, 2], [2, 4]] has det = 0 because row 2 duplicates row 1!",
                "Pensare che det = 0 significhi matrice nulla: [[1, 2], [2, 4]] ha det = 0 perché le righe sono dipendenti."
            ),
            keyTakeaways = listOf(
                LText("det(A) = signed area/volume scale factor.", "det(A) = fattore di scala con segno dell'area/volume."),
                LText("A matrix is invertible if and only if det(A) ≠ 0.", "Una matrice è invertibile se e solo se det(A) ≠ 0.")
            ),
            linkedLab = LabRoute.TRANSFORMS
        ),
        Lesson(
            id = "lad_inverses",
            moduleId = "mod_la_deep",
            chapter = LText("Systems & Inverses", "Sistemi e Inverse"),
            title = LText("Matrix Inverses & Solving Systems", "Matrici Inverse e Sistemi Lineari"),
            summary = LText(
                "Understand A⁻¹ as the 'undo button' for a linear transformation and when it cannot exist.",
                "Comprendi A⁻¹ come il tasto 'annulla' di una trasformazione lineare e quando non esiste."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 9,
            prerequisites = listOf("lad_determinant"),
            objectives = listOf(
                LText("Solve Ax = b conceptually using A⁻¹", "Risolvere Ax = b concettualmente usando A⁻¹"),
                LText("Recognize singular (non-invertible) matrices", "Riconoscere matrici singolari (non invertibili)")
            ),
            intuition = LText(
                "Just as dividing by 5 undoes multiplying by 5, multiplying by A⁻¹ undoes multiplying by A. If A squashes 2D onto a flat line (det = 0), information is lost forever so no undo exists.",
                "Così come dividere per 5 annulla moltiplicare per 5, A⁻¹ annulla A. Se A schiaccia lo spazio su una retta (det = 0), l'informazione è persa per sempre."
            ),
            analogy = LText(
                "Rotating +30° can be undone by rotating -30°. Flattening a clay cube onto a table cannot be uniquely un-flattened.",
                "Ruotare di +30° si annulla ruotando di -30°. Schiacciare un cubo di argilla sul tavolo non è reversibile."
            ),
            formula = "A^{-1} = \\frac{1}{ad - bc}\\begin{bmatrix} d & -b \\\\ -c & a \\end{bmatrix}",
            symbols = listOf(
                SymbolMeaning("A^{-1}", LText("Inverse matrix so A⁻¹A = I", "Matrice inversa tale che A⁻¹A = I")),
                SymbolMeaning("I", LText("Identity matrix (1s on diagonal, 0s elsewhere)", "Matrice identità"))
            ),
            workedExampleTitle = LText("Verify A·A⁻¹ = I", "Verifica A·A⁻¹ = I"),
            workedSteps = listOf(
                WorkedStep("A = [[2, 0], [0, 4]]", LText("Diagonal matrix scaling x by 2, y by 4.", "Scala x di 2 e y di 4.")),
                WorkedStep("A⁻¹ = [[0.5, 0], [0, 0.25]]", LText("Undo divides x by 2 and y by 4.", "L'inversa divide x per 2 e y per 4."))
            ),
            mlConnection = LText(
                "In practice we prefer numerical solvers (like np.linalg.solve) over explicitly computing A⁻¹ because they are faster and more accurate.",
                "In pratica si preferisce np.linalg.solve rispetto a calcolare A⁻¹ direttamente."
            ),
            commonMistake = LText(
                "Taking 1/entry element-by-element to invert a matrix. That only works for diagonal matrices!",
                "Fare 1/elemento cella per cella: funziona solo sulle matrici diagonali!"
            ),
            keyTakeaways = listOf(
                LText("A⁻¹ undoes A when det(A) ≠ 0.", "A⁻¹ annulla A quando det(A) ≠ 0."),
                LText("Use np.linalg.solve(A, b) instead of inv(A) @ b.", "Usa np.linalg.solve(A, b) invece di inv(A) @ b.")
            ),
            linkedLab = LabRoute.MATRICES
        ),
        Lesson(
            id = "lad_cosine_sim",
            moduleId = "mod_la_deep",
            chapter = LText("Similarity & Geometry", "Similarità e Geometria"),
            title = LText("Cosine Similarity & Embeddings", "Similarità Coseno ed Embedding"),
            summary = LText(
                "Compare meaning direction independent of length — the core metric of search and LLMs.",
                "Confronta la direzione del significato indipendentemente dalla lunghezza — la metrica chiave degli LLM."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("la2_dot_product", "la3_norms_proj"),
            objectives = listOf(
                LText("Compute cosine similarity between two vectors", "Calcolare la similarità coseno tra due vettori"),
                LText("Explain why it stays between -1 and +1", "Spiegare perché resta sempre tra -1 e +1")
            ),
            intuition = LText(
                "Suppose one article mentions 'matrix' 10 times and another mentions it 2 times in the same proportions. Euclidean distance sees them far apart, but cosine similarity notices both arrows point in the exact same direction!",
                "Se due testi parlano dello stesso argomento ma uno è più lungo, la distanza euclidea li vede lontani, mentre la similarità coseno nota che puntano nella stessa direzione!"
            ),
            analogy = LText(
                "Two compass needles pointing North have similarity +1 regardless of whether one needle is 2 cm or 10 cm long.",
                "Due aghi della bussola rivolti a Nord hanno similarità +1 indipendentemente dalla lunghezza."
            ),
            formula = "\\cos(\\theta) = \\frac{\\mathbf{u} \\cdot \\mathbf{v}}{\\|\\mathbf{u}\\|\\,\\|\\mathbf{v}\\|}",
            symbols = listOf(
                SymbolMeaning("u·v", LText("Dot product measuring raw alignment", "Prodotto scalare che misura l'allineamento")),
                SymbolMeaning("‖u‖", LText("Vector length (L2 norm)", "Lunghezza del vettore (norma L2)"))
            ),
            workedExampleTitle = LText("Comparing identical directions", "Confronto di direzioni identiche"),
            workedSteps = listOf(
                WorkedStep("u = [1, 2], v = [2, 4]", LText("v is simply 2× longer than u.", "v è lungo il doppio di u.")),
                WorkedStep("u·v = 2 + 8 = 10", LText("Numerator dot product.", "Numeratore.")),
                WorkedStep("‖u‖·‖v‖ = √5 · √20 = √100 = 10 → cos = 1.0", LText("Exact angle 0°: perfectly aligned.", "Angolo 0°: perfettamente allineati."))
            ),
            mlConnection = LText(
                "Used everywhere in RAG semantic search, recommendation engines, and transformer embedding lookup.",
                "Usata nella ricerca semantica RAG, nei sistemi di raccomandazione e negli embedding dei Transformer."
            ),
            commonMistake = LText(
                "Forgetting to divide by vector lengths — raw dot product rewards huge vectors even if they point poorly.",
                "Dimenticare di dividere per le norme dei vettori."
            ),
            keyTakeaways = listOf(
                LText("+1 = same direction, 0 = orthogonal, -1 = opposite.", "+1 = stessa direzione, 0 = ortogonali, -1 = opposti.")
            ),
            linkedLab = LabRoute.EMBEDDINGS
        ),
        Lesson(
            id = "lad_eigen_deep",
            moduleId = "mod_la_deep",
            chapter = LText("Spectral Ideas", "Idee Spettrali"),
            title = LText("Eigenvalues & Eigenvectors Intuition", "Intuizione su Autovalori e Autovettori"),
            summary = LText(
                "Discover the special directions a matrix only stretches without rotating — the engine of PCA.",
                "Scopri le direzioni speciali che una matrice scala senza ruotare — il motore della PCA."
            ),
            difficulty = Difficulty.ADVANCED,
            durationMinutes = 10,
            prerequisites = listOf("lad_determinant", "la5_transforms_eigen"),
            objectives = listOf(
                LText("Recognize Av = λv geometrically", "Riconoscere Av = λv geometricamente"),
                LText("Connect eigenvectors to Principal Component Analysis", "Collegare gli autovettori alla PCA")
            ),
            intuition = LText(
                "When a matrix transforms space, almost every arrow rotates onto a new line. Eigenvectors are the stubborn special arrows that stay on their exact same span and only get scaled by factor λ.",
                "Quando una matrice trasforma lo spazio, quasi ogni freccia ruota. Gli autovettori restano sulla stessa retta e cambiano solo lunghezza del fattore λ."
            ),
            analogy = LText(
                "A spinning globe tilts every city except the North–South axis, which stays pointing straight along itself.",
                "In un globo che gira tutto si sposta tranne l'asse Nord–Sud."
            ),
            formula = "A\\mathbf{v} = \\lambda \\mathbf{v}",
            symbols = listOf(
                SymbolMeaning("v", LText("Non-zero eigenvector (special direction)", "Autovettore non nullo (direzione speciale)")),
                SymbolMeaning("λ", LText("Eigenvalue (stretch factor along v)", "Autovalore (fattore di scala lungo v)"))
            ),
            workedExampleTitle = LText("Verifying an eigenvector directly", "Verifica diretta di un autovettore"),
            workedSteps = listOf(
                WorkedStep("A = [[2, 1], [1, 2]], v = [1, 1]", LText("Test whether [1, 1] keeps its direction.", "Verifica se [1, 1] mantiene la direzione.")),
                WorkedStep("A·v = [3, 3] = 3 · [1, 1]", LText("Yes! Eigenvalue λ = 3.", "Sì! Autovalore λ = 3."))
            ),
            mlConnection = LText(
                "PCA finds eigenvectors of the data covariance matrix: the biggest λ points along maximum data variance.",
                "La PCA trova gli autovettori della covarianza: l'autovalore più grande indica la varianza massima."
            ),
            commonMistake = LText(
                "Forgetting that the zero vector is excluded from being an eigenvector.",
                "Dimenticare che il vettore nullo non è mai un autovettore."
            ),
            keyTakeaways = listOf(
                LText("Eigenvectors keep direction; eigenvalues set stretch.", "Gli autovettori mantengono la direzione; gli autovalori danno la scala.")
            ),
            linkedLab = LabRoute.PCA_DIM
        )
    )
)
