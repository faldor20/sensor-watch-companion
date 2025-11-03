
Class Hierarchy

    java.lang.Object
        com.st.st25sdk.ftmprotocol.FtmCommands
        com.st.st25sdk.ftmprotocol.FtmProtocol

Interface Hierarchy

    java.util.EventListener
        com.st.st25sdk.ftmprotocol.FtmProtocol.TransferCompletionListener
        com.st.st25sdk.ftmprotocol.FtmProtocol.TransferProgressionListener
    com.st.st25sdk.ftmprotocol.FtmProtocol.FtmProtocolHook

Enum Class Hierarchy

    java.lang.Object
        java.lang.Enum<E> (implements java.lang.Comparable<T>, java.lang.constant.Constable, java.io.Serializable)
            com.st.st25sdk.ftmprotocol.FtmProtocol.ReceptionStatus
            com.st.st25sdk.ftmprotocol.FtmProtocol.State
            com.st.st25sdk.ftmprotocol.FtmProtocol.TestPoint
            com.st.st25sdk.ftmprotocol.FtmProtocol.TransferStatus

# ftmprotocol

description: Class implementing ST25DV FTM protocol

    FtmProtocol 
    public FtmProtocol(ST25DVTag st25DVTag)
    //////////////////////////////////////////

Method Details 

    setTag 
    public void setTag(ST25DVTag st25DVTag)
    stopFtmThread 
    public void stopFtmThread()
    cancelCurrentTransfer 
    public void cancelCurrentTransfer()
    Cancel current FTM transfer
    pauseCurrentTransfer 
    public void pauseCurrentTransfer()
    Pause current FTM transfer
    resumeCurrentTransfer 
    public void resumeCurrentTransfer()
    Resume current FTM transfer
    setNbrOfRetriesInCaseOfError 
    public void setNbrOfRetriesInCaseOfError(int nbrOfRetriesInCaseOfError)
    getFastCommandsUsage 
    public boolean getFastCommandsUsage()
    setFastCommandUsage 
    public void setFastCommandUsage(boolean useFastCommands)
    setSegmentLength 
    public void setSegmentLength(int nbrOfPacketsPerSegment)
                          throws STException
    Set Segment length. When transmitting data, the data to send is split in packets fitting in the Mailbox. Instead of acknowledging each packet individually (which would not be efficient), we acknowledge a group of packets. This group of packets is called SEGMENT.

    Parameters:
        nbrOfPacketsPerSegment - 
    Throws:
        STException

    sendFtmData 
    public void sendFtmData(byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     FtmProtocol.TransferCompletionListener transferCompletionListener,
     int timeOutInMs)
                     throws STException
    Function sending Fast Transfer Mode data. If 'isResponseExpected' is true, it will then wait for a response. This function will give the hand back immediately and the transfer will be processed ASYNCHRONOUSLY. The caller is notified of the progress and completion thanks to the two Listeners.

    Parameters:
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the NFC Reader should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer This parameter can be null if the application is not interested by the progression.
        transferCompletionListener - : Callback function notified to indicate the completion of the transfer
        timeOutInMs - : Time Out used when sending the command and waiting for the response
    Throws:
        STException

    sendFtmData 
    public void sendFtmData(byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     FtmProtocol.TransferCompletionListener transferCompletionListener,
     int timeOutInMs,
     byte flag)
                     throws STException
    Send Data through FTM

    Parameters:
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the NFC Reader should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer This parameter can be null if the application is not interested by the progression.
        transferCompletionListener - : Callback function notified to indicate the completion of the transfer
        timeOutInMs - : Time Out used when sending the command and waiting for the response
        flag - : Type V flag to use when sending the FTM commands
    Throws:
        STException

    sendFtmDataAndWaitForCompletion 
    public byte[] sendFtmDataAndWaitForCompletion(byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     int timeOutInMs)
                                           throws STException,
    InterruptedException
    Function sending Fast Transfer Mode data and waiting for completion. If 'isResponseExpected' is true, this function will then wait for a response. This command is SYNCHRONOUS. The calling thread is blocked until the transfer is done or cancelled by a call to cancelCurrentFtmTransfer().

    Parameters:
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the NFC Reader should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer. This parameter can be null if the application is not interested by the progression.
        timeOutInMs - : Time Out used when sending the command and waiting for the response
    Returns:
        The response from the NFC Tag.
    Throws:
        STException
        InterruptedException

    sendFtmDataAndWaitForCompletion 
    public byte[] sendFtmDataAndWaitForCompletion(byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     int timeOutInMs,
     byte flag)
                                           throws STException,
    InterruptedException
    Function sending Fast Transfer Mode data and waiting for completion. If 'isResponseExpected' is true, this function will then wait for a response. This command is SYNCHRONOUS. The calling thread is blocked until the transfer is done or cancelled by a call to cancelCurrentFtmTransfer().

    Parameters:
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the NFC Reader should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer This parameter can be null if the application is not interested by the progression.
        timeOutInMs - : Time Out used when sending the command and waiting for the response
        flag - : Type V flag to use when sending the FTM commands
    Returns:
        The response from the NFC Tag.
    Throws:
        STException
        InterruptedException

    getMaxTransmissionSize 
    public int getMaxTransmissionSize()
    Indicates the max length (in bytes) of the NFC commands.

    Returns:

    receiveData 
    public void receiveData(FtmProtocol.TransferProgressionListener transferProgressionListener)
                     throws STException
    Function used to read data from the tag.

    Parameters:
        transferProgressionListener - 
    Throws:
        STException

    resetTimeOfFirstError 
    public void resetTimeOfFirstError()
    setMinTimeInMsBetweenSendCmds 
    public void setMinTimeInMsBetweenSendCmds(long timeInMs)
    setMinTimeInMsBetweenReceiveCmds 
    public void setMinTimeInMsBetweenReceiveCmds(long timeInMs)
    setMinTimeInMsWhenWaitingAck 
    public void setMinTimeInMsWhenWaitingAck(long minTimeInMsWhenWaitingAck)
    readDynamicRegister 
    public byte readDynamicRegister(int configId,
     byte flag)
                             throws STException

    Throws:
        STException

    getCurrentPacketNumber 
    public int getCurrentPacketNumber()
    setFtmProtocolHook 
    public void setFtmProtocolHook(FtmProtocol.FtmProtocolHook ftmProtocolHook)
    Hook used during automatic tests

    Parameters:
        ftmProtocolHook - 

# ftmcommands

description: This class relies on FtmProtocol to send some basic commands like FTM_SEND_PICTURE, FTM_FW_UPGRADE...etc

Field Details 

    FTM_CMD_GET_BOARD_INFO 
    public static final byte FTM_CMD_GET_BOARD_INFO
    Command allowing to retrieve the board name and Firmware version

    See Also:
            Constant Field Values 

    FTM_CMD_SEND_PICTURE 
    public static final byte FTM_CMD_SEND_PICTURE
    Command to send a picture to a tag

    See Also:
            Constant Field Values 

    FTM_CMD_READ_PICTURE 
    public static final byte FTM_CMD_READ_PICTURE
    Command to read a picture from a tag

    See Also:
            Constant Field Values 

    FTM_CMD_STOPWATCH 
    public static final byte FTM_CMD_STOPWATCH
    Command to send stopwatch data

    See Also:
            Constant Field Values 

    FTM_CMD_FW_UPGRADE 
    public static final byte FTM_CMD_FW_UPGRADE
    Command to perform firmware upgrade

    See Also:
            Constant Field Values 

    FTM_CMD_SEND_DATA 
    public static final byte FTM_CMD_SEND_DATA
    Command to send some data to a tag

    See Also:
            Constant Field Values 

    FTM_CMD_READ_DATA 
    public static final byte FTM_CMD_READ_DATA
    Command to read some data from a tag

    See Also:
            Constant Field Values 

    FTM_CMD_SEND_PASSWORD 
    public static final byte FTM_CMD_SEND_PASSWORD
    Command to send a password to a tag

    See Also:
            Constant Field Values 

    FTM_CMD_READ_PICTURE_NO_ERROR_RECOVERY 
    public static final byte FTM_CMD_READ_PICTURE_NO_ERROR_RECOVERY
    Command to read a picture from a tag (without error recovery)

    See Also:
            Constant Field Values 

    FTM_CMD_READ_DATA_NO_ERROR_RECOVERY 
    public static final byte FTM_CMD_READ_DATA_NO_ERROR_RECOVERY
    Command to read some data from a tag (without error recovery)

    See Also:
            Constant Field Values 

    NO_ACK_REQUESTED 
    public static final byte NO_ACK_REQUESTED
    Parameter used to indicate that no acknownledge is expected

    See Also:
            Constant Field Values 

    ACK_REQUESTED 
    public static final byte ACK_REQUESTED
    Parameter used to indicate that an acknownledge is expected

    See Also:
            Constant Field Values 

    CMD_OK 
    public static final byte CMD_OK
    Command Status : Command OK

    See Also:
            Constant Field Values 

    CMD_ERROR 
    public static final byte CMD_ERROR
    Command Status : Command error

    See Also:
            Constant Field Values 

    CMD_INTERNAL_ERROR 
    public static final byte CMD_INTERNAL_ERROR
    Command Status : Internal error

    See Also:
            Constant Field Values 

    CMD_UNKNOWN 
    public static final byte CMD_UNKNOWN
    Command Status : Command unknown

    See Also:
            Constant Field Values 

    CMD_NOT_ALLOWED 
    public static final byte CMD_NOT_ALLOWED
    Command Status : Command not allowed

    See Also:
            Constant Field Values 

    DEFAULT_FTM_TIME_OUT_IN_MS 
    public static final int DEFAULT_FTM_TIME_OUT_IN_MS
    Default FTM Time Out

    See Also:
            Constant Field Values 

    SHORT_FTM_TIME_OUT_IN_MS 
    public static final int SHORT_FTM_TIME_OUT_IN_MS
    Short FTM Time Out

    See Also:
            Constant Field Values 

Constructor Details 

    FtmCommands 
    public FtmCommands(ST25DVTag st25DVTag)
    Constructor for FtmCommands

    Parameters:
        st25DVTag - 

Method Details 

    finalize 
    protected void finalize()
                     throws Throwable
    Function called when object is destroyed

    Overrides:
        finalize in class Object
    Throws:
        Throwable

    setTag 
    public void setTag(ST25DVTag st25DVTag)
    Set the ST25DVTag to use

    Parameters:
        st25DVTag - 

    sendCmd 
    public void sendCmd(byte cmdId,
     byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     FtmProtocol.TransferCompletionListener transferCompletionListener,
     int timeOutInMs)
                 throws STException
    This function sends a command + some data through the Fast Transfer Mode. This function will give the hand back immediately and the transfer will be processed ASYNCHRONOUSLY. The caller is notified of the progress and completion thanks to the two Listeners. This is a very light protocol where the data is prepended with a cmdId indicating the kind of data. The application is free to use any value for this cmdId. It is not mandatory to use this light protocol: The application can call sendFtmDataAndWaitForCompletion() if it prefers to use its own protocol. The data received in the response contain: - One byte containing (cmdId | 0x80) (which is used to check that the answer really corresponds to the command sent). - One byte containing a command status (CMD_OK, CMD_ERROR...) - Potentially: Some data The current function will check the data received and discard the first 2 bytes.

    Parameters:
        cmdId - : Indicates the kind of data sent.
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the phone should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer This parameter can be null if the application is not interested by the progression.
        transferCompletionListener - : Callback function notified to indicate the completion of the transfer
        timeOutInMs - : Time Out used when sending the command and waiting for the response
    Throws:
        STException

    sendCmd 
    public void sendCmd(byte cmdId,
     byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     FtmProtocol.TransferCompletionListener transferCompletionListener,
     int timeOutInMs,
     byte flag)
                 throws STException
    This function sends a command + some data through the Fast Transfer Mode. This function will give the hand back immediately and the transfer will be processed ASYNCHRONOUSLY. The caller is notified of the progress and completion thanks to the two Listeners. This is a very light protocol where the data is prepended with a cmdId indicating the kind of data. The application is free to use any value for this cmdId. It is not mandatory to use this light protocol: The application can call sendFtmDataAndWaitForCompletion() if it prefers to use its own protocol. The data received in the response contain: - One byte containing (cmdId | 0x80) (which is used to check that the answer really corresponds to the command sent). - One byte containing a command status (CMD_OK, CMD_ERROR...) - Potentially: Some data The current function will check the data received and discard the first 2 bytes.

    Parameters:
        cmdId - : Indicates the kind of data sent.
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the phone should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer This parameter can be null if the application is not interested by the progression.
        transferCompletionListener - : Callback function notified to indicate the completion of the transfer
        timeOutInMs - : Time Out used when sending the command and waiting for the response
        flag - : Type V flag to use when sending the FTM commands
    Throws:
        STException

    sendCmdAndWaitForCompletion 
    public byte[] sendCmdAndWaitForCompletion(byte cmdId,
     byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     int timeOutInMs)
                                       throws STException,
    InterruptedException
    This function sends a command + some data through the Fast Transfer Mode. This function is SYNCHRONOUS. The calling thread is blocked until the transfer is done or cancelled by a call to cancelCurrentFtmTransfer(). If 'isResponseExpected' is true, it will then wait for a response. This is a very light protocol where the data is prepended with a cmdId indicating the kind of data. The application is free to use any value for this cmdId. It is not mandatory to use this light protocol: The application can call sendFtmDataAndWaitForCompletion() if it prefers to use its own protocol. The data received in the response contain: - One byte containing (cmdId | 0x80) (which is used to check that the answer really corresponds to the command sent). - One byte containing a command status (CMD_OK, CMD_ERROR...) - Potentially: Some data The current function will check the data received and discard the first 2 bytes.

    Parameters:
        cmdId - : Indicates the kind of data sent.
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the phone should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer This parameter can be null if the application is not interested by the progression.
        timeOutInMs - : Time Out used when sending the command and waiting for the response
    Returns:
    Throws:
        STException
        InterruptedException

    sendCmdAndWaitForCompletion 
    public byte[] sendCmdAndWaitForCompletion(byte cmdId,
     byte[] data,
     boolean isErrorControlNeeded,
     boolean isResponseExpected,
     FtmProtocol.TransferProgressionListener transferProgressionListener,
     int timeOutInMs,
     byte flag)
                                       throws STException,
    InterruptedException
    This function sends a command + some data through the Fast Transfer Mode. This function is SYNCHRONOUS. The calling thread is blocked until the transfer is done or cancelled by a call to cancelCurrentFtmTransfer(). If 'isResponseExpected' is true, it will then wait for a response. This is a very light protocol where the data is prepended with a cmdId indicating the kind of data. The application is free to use any value for this cmdId. It is not mandatory to use this light protocol: The application can call sendFtmDataAndWaitForCompletion() if it prefers to use its own protocol. The data received in the response contain: - One byte containing (cmdId | 0x80) (which is used to check that the answer really corresponds to the command sent). - One byte containing a command status (CMD_OK, CMD_ERROR...) - Potentially: Some data The current function will check the data received and discard the first 2 bytes.

    Parameters:
        cmdId - : Indicates the kind of data sent.
        data - : Data to send
        isErrorControlNeeded - : Indicates if CRCs should be used to check transmission errors.
        isResponseExpected - : Indicates if, after sending this data, the phone should wait for a response.
        transferProgressionListener - : Callback function notified to indicate the progression of the transfer This parameter can be null if the application is not interested by the progression.
        timeOutInMs - : Time Out used when sending the command and waiting for the response
        flag - : Type V flag to use when sending the FTM commands
    Returns:
    Throws:
        STException
        InterruptedException

    cancelCurrentTransfer 
    public void cancelCurrentTransfer()
    Cancel current FTM transfer
    pauseCurrentTransfer 
    public void pauseCurrentTransfer()
    Pause current FTM transfer
    resumeCurrentTransfer 
    public void resumeCurrentTransfer()
    Resume current FTM transfer
    getFastCommandsUsage 
    public boolean getFastCommandsUsage()
    Indicates if "Fast" commands are used. NB: Fast commands are not available on Android!

    Returns:

    setFastCommandUsage 
    public void setFastCommandUsage(boolean useFastCommands)
    Indicates if "Fast" commands should be used. NB: Fast commands are not available on Android!

    Parameters:
        useFastCommands - 

    setSegmentLength 
    public void setSegmentLength(int nbrOfPacketsPerSegment)
                          throws STException
    Set Segment length. When transmitting data, the data to send is split in packets fitting in the Mailbox. Instead of acknowledging each packet individually (which would not be efficient), we acknowledge a group of packets. This group of packets is called SEGMENT.

    Parameters:
        nbrOfPacketsPerSegment - 
    Throws:
        STException

    setNbrOfRetriesInCaseOfError 
    public void setNbrOfRetriesInCaseOfError(int nbrOfRetriesInCaseOfError)
    Set number of retry in case of error

    Parameters:
        nbrOfRetriesInCaseOfError - 

    setMinTimeInMsWhenWaitingAck 
    public void setMinTimeInMsWhenWaitingAck(long minTimeInMsWhenWaitingAck)
    Set the minimum duration between 2 consecutive calls to read the MB status when waiting an acknowledge

    Parameters:
        minTimeInMsWhenWaitingAck - 

    setMinTimeInMsBetweenConsecutiveCmds 
    @Deprecated
    public void setMinTimeInMsBetweenConsecutiveCmds(long timeInMs)
    Deprecated.
    Set the minimum duration between consecutive commands.

    Parameters:
        timeInMs - 

    setMinTimeInMsBetweenSendCmds 
    public void setMinTimeInMsBetweenSendCmds(long timeInMs)
    Set the minimum duration between FTM send commands. It allows to let time to the Firmware to process the data sent

    Parameters:
        timeInMs - 

    setMinTimeInMsBetweenReceiveCmds 
    public void setMinTimeInMsBetweenReceiveCmds(long timeInMs)
    Set the minimum duration between FTM receive commands. It allows to let time to the Firmware to prepare some new data

    Parameters:
        timeInMs - 

