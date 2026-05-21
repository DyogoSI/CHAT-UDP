#!/bin/bash
echo "Compilando UDP Chat..."

mkdir -p bin

javac -encoding UTF-8 -d bin \
  src/br/edu/ifsuldeminas/sd/chat/ChatException.java \
  src/br/edu/ifsuldeminas/sd/chat/MessageContainer.java \
  src/br/edu/ifsuldeminas/sd/chat/Sender.java \
  src/br/edu/ifsuldeminas/sd/chat/Receiver.java \
  src/br/edu/ifsuldeminas/sd/chat/UDPSender.java \
  src/br/edu/ifsuldeminas/sd/chat/UDPReceiver.java \
  src/br/edu/ifsuldeminas/sd/chat/ChatFactory.java \
  src/br/edu/ifsuldeminas/sd/chat/client/SysOutContainer.java \
  src/br/edu/ifsuldeminas/sd/chat/client/Chat.java \
  src/br/edu/ifsuldeminas/sd/chat/client/SwingChatUI.java

if [ $? -eq 0 ]; then
  echo ""
  echo "Compilação concluída! Arquivos em: bin/"
  echo ""
  echo "Para executar a interface gráfica:"
  echo "  java -cp bin br.edu.ifsuldeminas.sd.chat.client.SwingChatUI"
  echo ""
  echo "Para executar o cliente de console:"
  echo "  java -cp bin br.edu.ifsuldeminas.sd.chat.client.Chat"
else
  echo "Erro na compilação."
fi
