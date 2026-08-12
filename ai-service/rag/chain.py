
from google import genai


from config import GEMINI_API_KEY
from rag.loader import load
from rag.splitter import split
from rag.embedding import embed
from rag.vector_space import save_chunks, delete_chunks
from rag.retriever import retrieve
from rag.prompt import build_prompt

client = genai.Client(api_key=GEMINI_API_KEY)


def ingestion(file_bytes:bytes,filename:str,document_id:str,username:str) :

    text = load(file_bytes,filename)
    print(f"Filename={filename}, Length={len(text)}, Text={repr(text[:300])}")
    chunks = split(text)

    for i,chunk in enumerate(chunks):
        save_chunks(document_id,username,chunk,embed(chunk),i)

    return len(chunks)

def ask(question:str , username:str , document_id:str) -> str:

    chunks = retrieve(question,username,document_id)
    if not chunks:
        return "I don't have that information in my documents."

    prompt = build_prompt(chunks,question)
    print("Using model: gemini-3.6-flash")
    response = client.models.generate_content(
       model="gemini-3.6-flash",
       contents=prompt
    )

    if not response.text:
       return "We don't have an answer"

    return response.text

def remove_document(document_id: str, username: str):
    delete_chunks(document_id, username)